package com.example.data

import com.example.data.local.AssessmentSessionDao
import com.example.data.local.AssessmentSessionEntity
import com.example.data.local.EngagementDao
import com.example.data.local.EngagementEntity
import com.example.data.local.ProClarityDatabase
import com.example.data.local.SyncOutboxDao
import com.example.data.local.SyncOutboxEntity
import com.example.data.local.UserProfileDao
import com.example.data.local.UserProfileEntity
import com.example.data.sync.SyncScheduler
import com.example.domain.model.CvAttachmentMetadata
import com.example.domain.model.EngagementStage
import com.example.domain.model.QuestionnaireType
import com.example.domain.model.SyncStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

class OfflineOnboardingRepository(
    private val userProfileDao: UserProfileDao,
    private val engagementDao: EngagementDao,
    private val assessmentSessionDao: AssessmentSessionDao,
    private val syncOutboxDao: SyncOutboxDao,
    private val syncScheduler: SyncScheduler,
    private val clockMs: () -> Long = { System.currentTimeMillis() }
) {
    private val assessmentWriteMutex = Mutex()

    constructor(
        database: ProClarityDatabase,
        syncScheduler: SyncScheduler,
        clockMs: () -> Long = { System.currentTimeMillis() }
    ) : this(
        userProfileDao = database.userProfileDao(),
        engagementDao = database.engagementDao(),
        assessmentSessionDao = database.assessmentSessionDao(),
        syncOutboxDao = database.syncOutboxDao(),
        syncScheduler = syncScheduler,
        clockMs = clockMs
    )

    val profileFlow: Flow<UserProfileEntity?> = userProfileDao.observeProfile()
    val engagementFlow: Flow<EngagementEntity?> = engagementDao.observeEngagement()
    val sessionsFlow: Flow<List<AssessmentSessionEntity>> =
        assessmentSessionDao.observeSessionsForEngagement()
    val outboxItemsFlow: Flow<List<SyncOutboxEntity>> = syncOutboxDao.observeOutboxItems()
    val pendingOutboxCountFlow: Flow<Int> = syncOutboxDao.observePendingCount()

    fun observeSession(type: QuestionnaireType): Flow<AssessmentSessionEntity?> {
        val sessionId = AssessmentSessionEntity.sessionIdFor(
            engagementId = EngagementEntity.DEFAULT_ENGAGEMENT_ID,
            type = type
        )
        return assessmentSessionDao.observeSession(sessionId)
    }

    suspend fun saveOnboardingProfile(
        experienceYears: Int,
        targetRoles: List<String>,
        targetMarkets: List<String>,
        cvAttachment: CvAttachmentMetadata?,
        advanceToAssess: Boolean
    ): EngagementEntity {
        val now = clockMs()
        val cleanRoles = targetRoles.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        val cleanMarkets = targetMarkets.map { it.trim().uppercase() }.filter { it.isNotEmpty() }.distinct()

        val profile = UserProfileEntity(
            id = UserProfileEntity.DEFAULT_PROFILE_ID,
            experienceYears = experienceYears.coerceIn(0, 60),
            targetRoles = cleanRoles,
            targetMarkets = cleanMarkets,
            cvUri = cvAttachment?.uriString,
            cvFileName = cvAttachment?.fileName,
            cvMimeType = cvAttachment?.mimeType,
            cvSizeBytes = cvAttachment?.sizeBytes,
            updatedAtEpochMs = now
        )
        userProfileDao.upsertProfile(profile)

        val recommendedTier = inferTierName(experienceYears)
        val existingEngagement = engagementDao.getEngagementOnce()
        val nextStage = when {
            existingEngagement?.stage == EngagementStage.ANALYSE -> EngagementStage.ANALYSE
            advanceToAssessmentOrKeep(advanceToAssess, existingEngagement?.stage) -> EngagementStage.ASSESS
            else -> EngagementStage.ONBOARD
        }

        val engagement = EngagementEntity(
            id = EngagementEntity.DEFAULT_ENGAGEMENT_ID,
            profileId = profile.id,
            recommendedTierName = recommendedTier,
            stage = nextStage,
            updatedAtEpochMs = now
        )
        engagementDao.upsertEngagement(engagement)

        enqueueOutbox(
            entityType = "USER_PROFILE",
            entityId = profile.id,
            payloadSummary = "exp=${profile.experienceYears}y;roles=${cleanRoles.joinToString(",")};markets=${cleanMarkets.joinToString(",")};cv=${profile.cvFileName ?: "none"}",
            now = now
        )
        syncScheduler.enqueueSync()
        return engagement
    }

    suspend fun saveAnswerImmediate(
        questionnaireType: QuestionnaireType,
        questionId: String,
        score: Int,
        nextQuestionIndex: Int
    ): AssessmentSessionEntity = assessmentWriteMutex.withLock {
        val now = clockMs()
        val questions = PsychometricQuestionBank.getQuestions(questionnaireType)
        val sessionId = AssessmentSessionEntity.sessionIdFor(
            engagementId = EngagementEntity.DEFAULT_ENGAGEMENT_ID,
            type = questionnaireType
        )
        val existingSession = assessmentSessionDao.getSessionOnce(sessionId)

        val updatedAnswers = (existingSession?.answers ?: emptyMap()).toMutableMap().apply {
            this[questionId] = score.coerceIn(1, 5)
        }

        val clampedIndex = nextQuestionIndex.coerceIn(0, (questions.size - 1).coerceAtLeast(0))

        val session = AssessmentSessionEntity(
            id = sessionId,
            engagementId = EngagementEntity.DEFAULT_ENGAGEMENT_ID,
            questionnaireType = questionnaireType,
            answers = updatedAnswers,
            totalQuestions = questions.size,
            currentQuestionIndex = clampedIndex,
            isSubmitted = false,
            startedAtEpochMs = existingSession?.startedAtEpochMs ?: now,
            updatedAtEpochMs = now,
            submittedAtEpochMs = null
        )
        assessmentSessionDao.upsertSession(session)

        ensureEngagementAtLeastAssess(now)
        session
    }

    suspend fun updateCurrentQuestionIndex(
        questionnaireType: QuestionnaireType,
        questionIndex: Int
    ) {
        val now = clockMs()
        val questions = PsychometricQuestionBank.getQuestions(questionnaireType)
        val sessionId = AssessmentSessionEntity.sessionIdFor(
            engagementId = EngagementEntity.DEFAULT_ENGAGEMENT_ID,
            type = questionnaireType
        )
        val existing = assessmentSessionDao.getSessionOnce(sessionId)
        val clamped = questionIndex.coerceIn(0, (questions.size - 1).coerceAtLeast(0))

        if (existing != null) {
            assessmentSessionDao.upsertSession(
                existing.copy(
                    currentQuestionIndex = clamped,
                    updatedAtEpochMs = now
                )
            )
        } else {
            assessmentSessionDao.upsertSession(
                AssessmentSessionEntity(
                    id = sessionId,
                    engagementId = EngagementEntity.DEFAULT_ENGAGEMENT_ID,
                    questionnaireType = questionnaireType,
                    answers = emptyMap(),
                    totalQuestions = questions.size,
                    currentQuestionIndex = clamped,
                    isSubmitted = false,
                    startedAtEpochMs = now,
                    updatedAtEpochMs = now,
                    submittedAtEpochMs = null
                )
            )
        }
    }

    suspend fun submitAssessment(questionnaireType: QuestionnaireType): Result<AssessmentSessionEntity> {
        val now = clockMs()
        val questions = PsychometricQuestionBank.getQuestions(questionnaireType)
        val sessionId = AssessmentSessionEntity.sessionIdFor(
            engagementId = EngagementEntity.DEFAULT_ENGAGEMENT_ID,
            type = questionnaireType
        )
        val existing = assessmentSessionDao.getSessionOnce(sessionId)
            ?: return Result.failure(IllegalStateException("No responses recorded yet."))

        if (existing.answers.size < questions.size) {
            return Result.failure(
                IllegalStateException(
                    "Please answer all ${questions.size} prompts (${existing.answers.size}/${questions.size} completed)."
                )
            )
        }

        val submitted = existing.copy(
            isSubmitted = true,
            updatedAtEpochMs = now,
            submittedAtEpochMs = now
        )
        assessmentSessionDao.upsertSession(submitted)

        val currentEngagement = engagementDao.getEngagementOnce()
        val updatedEngagement = if (currentEngagement != null) {
            currentEngagement.copy(
                stage = EngagementStage.ANALYSE,
                updatedAtEpochMs = now
            )
        } else {
            EngagementEntity(
                id = EngagementEntity.DEFAULT_ENGAGEMENT_ID,
                profileId = UserProfileEntity.DEFAULT_PROFILE_ID,
                recommendedTierName = questionnaireType.alignedTier,
                stage = EngagementStage.ANALYSE,
                updatedAtEpochMs = now
            )
        }
        engagementDao.upsertEngagement(updatedEngagement)

        enqueueOutbox(
            entityType = "ASSESSMENT_SESSION",
            entityId = submitted.id,
            payloadSummary = "type=${questionnaireType.name};answers=${submitted.answers.size}/${submitted.totalQuestions};submitted=true",
            now = now
        )
        enqueueOutbox(
            entityType = "ENGAGEMENT",
            entityId = updatedEngagement.id,
            payloadSummary = "stage=${EngagementStage.ANALYSE.name};tier=${updatedEngagement.recommendedTierName}",
            now = now + 1L
        )
        syncScheduler.enqueueSync()
        return Result.success(submitted)
    }

    suspend fun reopenAssessment(questionnaireType: QuestionnaireType) {
        val now = clockMs()
        val sessionId = AssessmentSessionEntity.sessionIdFor(
            engagementId = EngagementEntity.DEFAULT_ENGAGEMENT_ID,
            type = questionnaireType
        )
        val existing = assessmentSessionDao.getSessionOnce(sessionId) ?: return
        assessmentSessionDao.upsertSession(
            existing.copy(
                isSubmitted = false,
                currentQuestionIndex = 0,
                updatedAtEpochMs = now,
                submittedAtEpochMs = null
            )
        )
        val engagement = engagementDao.getEngagementOnce()
        if (engagement != null && engagement.stage == EngagementStage.ANALYSE) {
            engagementDao.updateStage(engagement.id, EngagementStage.ASSESS, now)
        }
    }

    fun triggerManualSync() {
        syncScheduler.enqueueSync()
    }

    private suspend fun ensureEngagementAtLeastAssess(now: Long) {
        val existing = engagementDao.getEngagementOnce()
        if (existing == null) {
            engagementDao.upsertEngagement(
                EngagementEntity(
                    id = EngagementEntity.DEFAULT_ENGAGEMENT_ID,
                    profileId = UserProfileEntity.DEFAULT_PROFILE_ID,
                    recommendedTierName = "PRO",
                    stage = EngagementStage.ASSESS,
                    updatedAtEpochMs = now
                )
            )
        } else if (existing.stage == EngagementStage.ONBOARD) {
            engagementDao.updateStage(existing.id, EngagementStage.ASSESS, now)
        }
    }

    private suspend fun enqueueOutbox(
        entityType: String,
        entityId: String,
        payloadSummary: String,
        now: Long
    ) {
        val outboxId = "outbox_${entityType}_${UUID.randomUUID()}"
        syncOutboxDao.upsertOutboxItem(
            SyncOutboxEntity(
                id = outboxId,
                entityType = entityType,
                entityId = entityId,
                payloadSummary = payloadSummary,
                status = SyncStatus.PENDING,
                retryCount = 0,
                lastError = null,
                createdAtEpochMs = now,
                syncedAtEpochMs = null
            )
        )
    }

    private fun advanceToAssessmentOrKeep(advance: Boolean, existingStage: EngagementStage?): Boolean {
        return advance || existingStage == EngagementStage.ASSESS
    }

    private fun inferTierName(experienceYears: Int): String = when {
        experienceYears <= 3 -> "MODEST"
        experienceYears <= 8 -> "PRO"
        else -> "PREMIUM"
    }
}
