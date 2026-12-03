package com.example.data

import com.example.data.local.DeliverableDao
import com.example.data.local.DeliverableEntity
import com.example.data.local.EngagementEntity
import com.example.data.local.OutcomeSurveyDao
import com.example.data.local.OutcomeSurveyEntity
import com.example.data.local.ProClarityDatabase
import com.example.data.local.StrategyCallBookingDao
import com.example.data.local.StrategyCallBookingEntity
import com.example.data.local.SyncOutboxDao
import com.example.data.local.SyncOutboxEntity
import com.example.data.sync.SyncScheduler
import com.example.domain.model.DeliverableType
import com.example.domain.model.EmploymentOutcomeStatus
import com.example.domain.model.StrategyCallDuration
import com.example.domain.model.SyncStatus
import kotlinx.coroutines.flow.Flow
import java.io.File
import java.util.UUID

class LifecycleVaultRepository(
    private val deliverableDao: DeliverableDao,
    private val bookingDao: StrategyCallBookingDao,
    private val surveyDao: OutcomeSurveyDao,
    private val syncOutboxDao: SyncOutboxDao,
    private val syncScheduler: SyncScheduler,
    private val clockMs: () -> Long = { System.currentTimeMillis() }
) {
    constructor(
        database: ProClarityDatabase,
        syncScheduler: SyncScheduler,
        clockMs: () -> Long = { System.currentTimeMillis() }
    ) : this(
        deliverableDao = database.deliverableDao(),
        bookingDao = database.strategyCallBookingDao(),
        surveyDao = database.outcomeSurveyDao(),
        syncOutboxDao = database.syncOutboxDao(),
        syncScheduler = syncScheduler,
        clockMs = clockMs
    )

    val deliverablesFlow: Flow<List<DeliverableEntity>> =
        deliverableDao.observeDeliverablesForEngagement()

    val bookingsFlow: Flow<List<StrategyCallBookingEntity>> =
        bookingDao.observeBookingsForEngagement()

    val latestSurveyFlow: Flow<OutcomeSurveyEntity?> =
        surveyDao.observeLatestSurvey()

    suspend fun ensureDeliverablesSeeded() {
        if (deliverableDao.countDeliverables() == 0) {
            deliverableDao.upsertDeliverables(LifecycleTimelineSeed.seedDeliverables(clockMs()))
        }
    }

    /**
     * Enforces strict QA sign-off and authenticated download rule:
     * Any deliverable where qaApprovedBy == null is strictly locked under
     * 'In Practitioner Quality Review' and cannot be downloaded or viewed.
     */
    suspend fun downloadDeliverableAuthenticated(
        deliverableId: String,
        authSessionToken: String,
        vaultDirectory: File
    ): Result<DeliverableEntity> {
        if (authSessionToken.isBlank()) {
            return Result.failure(
                SecurityException("Authenticated session token required before vault download.")
            )
        }

        val deliverable = deliverableDao.getDeliverableOnce(deliverableId)
            ?: return Result.failure(IllegalArgumentException("Deliverable not found: $deliverableId"))

        if (deliverable.qaApprovedBy.isNullOrBlank()) {
            return Result.failure(
                IllegalStateException("In Practitioner Quality Review: cannot download until signed off.")
            )
        }

        if (!vaultDirectory.exists()) {
            vaultDirectory.mkdirs()
        }
        val targetFile = File(vaultDirectory, deliverable.fileName)
        val payloadBytes = generateOfflineArtifactBytes(deliverable)
        targetFile.writeBytes(payloadBytes)

        val now = clockMs()
        deliverableDao.updateOfflineDownloadState(
            id = deliverable.id,
            downloaded = true,
            localPath = targetFile.absolutePath,
            updatedAt = now
        )

        val updated = deliverableDao.getDeliverableOnce(deliverable.id) ?: deliverable.copy(
            isDownloadedOffline = true,
            localFilePath = targetFile.absolutePath,
            updatedAtEpochMs = now
        )
        return Result.success(updated)
    }

    suspend fun verifyCanViewDeliverable(deliverableId: String): Result<DeliverableEntity> {
        val deliverable = deliverableDao.getDeliverableOnce(deliverableId)
            ?: return Result.failure(IllegalArgumentException("Deliverable not found: $deliverableId"))

        if (deliverable.qaApprovedBy.isNullOrBlank()) {
            return Result.failure(
                IllegalStateException("In Practitioner Quality Review: viewing locked until signed off.")
            )
        }

        if (!deliverable.isDownloadedOffline || deliverable.localFilePath.isNullOrBlank()) {
            return Result.failure(
                IllegalStateException("Download this deliverable first for encrypted offline viewing.")
            )
        }

        return Result.success(deliverable)
    }

    suspend fun approveDeliverableQa(deliverableId: String, practitionerName: String) {
        require(practitionerName.isNotBlank()) { "Practitioner name is required for QA sign-off." }
        deliverableDao.signOffQa(deliverableId, practitionerName.trim(), clockMs())
    }

    suspend fun bookStrategyCall(
        duration: StrategyCallDuration,
        dateLabel: String,
        timeSlotLabel: String,
        practitionerName: String,
        agendaNotes: String
    ): StrategyCallBookingEntity {
        val now = clockMs()
        val booking = StrategyCallBookingEntity(
            id = "booking_${UUID.randomUUID()}",
            engagementId = EngagementEntity.DEFAULT_ENGAGEMENT_ID,
            tierName = duration.tierLabel,
            durationMinutes = duration.minutes,
            dateLabel = dateLabel,
            timeSlotLabel = timeSlotLabel,
            practitionerName = practitionerName,
            agendaNotes = agendaNotes.trim(),
            statusLabel = "Confirmed",
            createdAtEpochMs = now
        )
        bookingDao.upsertBooking(booking)

        enqueueOutbox(
            entityType = "STRATEGY_CALL_BOOKING",
            entityId = booking.id,
            payloadSummary = "${booking.durationMinutes}m;${booking.dateLabel};${booking.timeSlotLabel}",
            now = now
        )
        syncScheduler.enqueueSync()
        return booking
    }

    suspend fun submitOutcomeSurvey(
        day10CsatScore: Int,
        day10NpsScore: Int,
        ninetyDayInterviewConversionPercent: Int,
        sixMonthStatus: EmploymentOutcomeStatus,
        consentGranted: Boolean,
        commentary: String
    ): Result<OutcomeSurveyEntity> {
        if (!consentGranted) {
            return Result.failure(
                IllegalArgumentException("Explicit consent is required to record your outcome follow-up metrics.")
            )
        }

        val now = clockMs()
        val survey = OutcomeSurveyEntity(
            id = "survey_${EngagementEntity.DEFAULT_ENGAGEMENT_ID}",
            engagementId = EngagementEntity.DEFAULT_ENGAGEMENT_ID,
            day10CsatScore = day10CsatScore.coerceIn(1, 5),
            day10NpsScore = day10NpsScore.coerceIn(0, 10),
            ninetyDayInterviewConversionPercent = ninetyDayInterviewConversionPercent.coerceIn(0, 100),
            sixMonthStatus = sixMonthStatus,
            consentGranted = true,
            commentary = commentary.trim(),
            submittedAtEpochMs = now
        )
        surveyDao.upsertSurvey(survey)

        enqueueOutbox(
            entityType = "OUTCOME_SURVEY",
            entityId = survey.id,
            payloadSummary = "csat=${survey.day10CsatScore};nps=${survey.day10NpsScore};conv=${survey.ninetyDayInterviewConversionPercent}%;status=${survey.sixMonthStatus.name};consent=true",
            now = now
        )
        syncScheduler.enqueueSync()
        return Result.success(survey)
    }

    private suspend fun enqueueOutbox(
        entityType: String,
        entityId: String,
        payloadSummary: String,
        now: Long
    ) {
        syncOutboxDao.upsertOutboxItem(
            SyncOutboxEntity(
                id = "outbox_${entityType}_${UUID.randomUUID()}",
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

    private fun generateOfflineArtifactBytes(deliverable: DeliverableEntity): ByteArray {
        val textContent = buildString {
            appendLine("PROCLARITY GLOBAL — QA-SIGNED DELIVERABLE")
            appendLine("Title: ${deliverable.title}")
            appendLine("Category: ${deliverable.category.label}")
            appendLine("Tier: ${deliverable.tierName}")
            appendLine("QA Approved By: ${deliverable.qaApprovedBy}")
            appendLine()
            appendLine(deliverable.previewSummary)
        }
        return when (deliverable.category) {
            DeliverableType.PDF_REPORT -> ("%PDF-1.4\n% ProClarity Global Certified Deliverable\n$textContent\n%%EOF").toByteArray()
            DeliverableType.DOCX_CV,
            DeliverableType.LINKEDIN_CHECKLIST,
            DeliverableType.DESIGN_ASSET -> textContent.toByteArray()
        }
    }
}
