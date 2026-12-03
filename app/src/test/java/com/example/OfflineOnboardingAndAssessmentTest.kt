package com.example

import android.content.Context
import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.test.core.app.ApplicationProvider
import androidx.work.ListenableWorker
import androidx.work.testing.TestListenableWorkerBuilder
import com.example.data.OfflineOnboardingRepository
import com.example.data.PsychometricQuestionBank
import com.example.data.local.ProClarityDatabase
import com.example.data.local.SyncOutboxEntity
import com.example.data.sync.DefaultOutboxSyncGateway
import com.example.data.sync.NoOpSyncScheduler
import com.example.data.sync.OutboxSyncGateway
import com.example.data.sync.SyncOutboxWorker
import com.example.domain.model.EngagementStage
import com.example.domain.model.QuestionnaireType
import com.example.domain.model.SyncStatus
import com.example.ui.assessment.AssessmentRunnerViewModel
import com.example.ui.intake.CvDocumentValidator
import com.example.ui.intake.CvValidationResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class OfflineOnboardingAndAssessmentTest {

    private lateinit var context: Context
    private lateinit var database: ProClarityDatabase
    private lateinit var syncScheduler: NoOpSyncScheduler
    private lateinit var repository: OfflineOnboardingRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        database = ProClarityDatabase.createInMemory(context)
        syncScheduler = NoOpSyncScheduler()
        repository = OfflineOnboardingRepository(database, syncScheduler)
        SyncOutboxWorker.databaseOverride = database
        SyncOutboxWorker.gatewayOverride = DefaultOutboxSyncGateway()
    }

    @After
    fun teardown() {
        SyncOutboxWorker.databaseOverride = null
        SyncOutboxWorker.gatewayOverride = null
        database.close()
    }

    @Test
    fun cvValidator_enforcesNullUriMimeTypeAnd15MbGuards() {
        // Null URI guard
        assertEquals(
            CvValidationResult.Cancelled,
            CvDocumentValidator.validateMetadataDirect(
                uri = null,
                mimeType = "application/pdf",
                fileName = "resume.pdf",
                sizeBytes = 1024L
            )
        )

        val dummyUri = Uri.parse("content://com.example.docs/1")

        // Unsupported MIME type guard
        val badMime = CvDocumentValidator.validateMetadataDirect(
            uri = dummyUri,
            mimeType = "text/plain",
            fileName = "notes.txt",
            sizeBytes = 500L
        )
        assertTrue(badMime is CvValidationResult.Invalid)

        // > 15 MB size guard
        val oversized = CvDocumentValidator.validateMetadataDirect(
            uri = dummyUri,
            mimeType = "application/pdf",
            fileName = "huge.pdf",
            sizeBytes = CvDocumentValidator.MAX_CV_SIZE_BYTES + 1L
        )
        assertTrue(oversized is CvValidationResult.Invalid)

        // Valid PDF and DOCX
        val validPdf = CvDocumentValidator.validateMetadataDirect(
            uri = dummyUri,
            mimeType = "application/pdf",
            fileName = "Executive_CV.pdf",
            sizeBytes = 2_400_000L
        )
        assertTrue(validPdf is CvValidationResult.Valid)

        val validDocx = CvDocumentValidator.validateMetadataDirect(
            uri = dummyUri,
            mimeType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            fileName = "Executive_CV.docx",
            sizeBytes = 1_200_000L
        )
        assertTrue(validDocx is CvValidationResult.Valid)
    }

    @Test
    fun onboardingSave_persistsToRoomFlowAndQueuesSyncOutboxWorker() = runBlocking {
        val engagement = repository.saveOnboardingProfile(
            experienceYears = 6,
            targetRoles = listOf("Product Manager", "Head of Strategy"),
            targetMarkets = listOf("NG", "UK"),
            cvAttachment = null,
            advanceToAssess = false
        )

        assertEquals(EngagementStage.ONBOARD, engagement.stage)
        assertEquals("PRO", engagement.recommendedTierName)
        assertEquals(1, syncScheduler.enqueueCalls)

        val profile = repository.profileFlow.first()
        assertNotNull(profile)
        assertEquals(6, profile!!.experienceYears)
        assertEquals(listOf("Product Manager", "Head of Strategy"), profile.targetRoles)
        assertEquals(listOf("NG", "UK"), profile.targetMarkets)

        assertEquals(1, repository.pendingOutboxCountFlow.first())

        // Execute WorkManager CoroutineWorker
        val worker = TestListenableWorkerBuilder<SyncOutboxWorker>(context).build()
        val result = worker.doWork()
        assertEquals(ListenableWorker.Result.success(), result)

        assertEquals(0, repository.pendingOutboxCountFlow.first())
        val outboxItems = repository.outboxItemsFlow.first()
        assertEquals(1, outboxItems.size)
        assertEquals(SyncStatus.SYNCED, outboxItems.first().status)
    }

    @Test
    fun syncOutboxWorker_retriesOnGatewayFailureAndIncrementsRetryCount() = runBlocking {
        repository.saveOnboardingProfile(
            experienceYears = 2,
            targetRoles = listOf("Analyst"),
            targetMarkets = listOf("NG"),
            cvAttachment = null,
            advanceToAssess = false
        )

        SyncOutboxWorker.gatewayOverride = object : OutboxSyncGateway {
            override suspend fun pushOutboxItem(item: SyncOutboxEntity): Result<Unit> =
                Result.failure(RuntimeException("Simulated offline timeout"))
        }

        val worker = TestListenableWorkerBuilder<SyncOutboxWorker>(context).build()
        val result = worker.doWork()
        assertEquals(ListenableWorker.Result.retry(), result)

        val items = repository.outboxItemsFlow.first()
        assertEquals(SyncStatus.FAILED, items.first().status)
        assertEquals(1, items.first().retryCount)
    }

    @Test
    fun assessmentRunner_persistsEveryTapSurvivesProcessDeathAndTransitionsToAnalyse() = runBlocking {
        // Initial onboarding state
        repository.saveOnboardingProfile(
            experienceYears = 5,
            targetRoles = listOf("Operations Manager"),
            targetMarkets = listOf("NG", "AE"),
            cvAttachment = null,
            advanceToAssess = false
        )
        assertEquals(EngagementStage.ONBOARD, repository.engagementFlow.first()?.stage)

        // Tap 3 answers in DISC_BIG5
        val questions = PsychometricQuestionBank.getQuestions(QuestionnaireType.DISC_BIG5)
        repository.saveAnswerImmediate(QuestionnaireType.DISC_BIG5, questions[0].id, 5, 1)
        repository.saveAnswerImmediate(QuestionnaireType.DISC_BIG5, questions[1].id, 4, 2)
        repository.saveAnswerImmediate(QuestionnaireType.DISC_BIG5, questions[2].id, 3, 3)

        // Stage automatically transitioned ONBOARD -> ASSESS on answer
        assertEquals(EngagementStage.ASSESS, repository.engagementFlow.first()?.stage)

        // Simulate process death: instantiate fresh ViewModel with restored SavedStateHandle
        val restoredSavedState = SavedStateHandle(
            mapOf(
                AssessmentRunnerViewModel.KEY_QUESTIONNAIRE to QuestionnaireType.DISC_BIG5.name,
                AssessmentRunnerViewModel.KEY_QUESTION_INDEX to 3
            )
        )
        val restoredVm = AssessmentRunnerViewModel(repository, restoredSavedState)

        // Wait briefly for flow emission
        val restoredSession = repository.observeSession(QuestionnaireType.DISC_BIG5).first()
        assertNotNull(restoredSession)
        assertEquals(3, restoredSession!!.answers.size)
        assertEquals(5, restoredSession.answers[questions[0].id])
        assertFalse(restoredSession.isSubmitted)
        assertEquals(3, restoredVm.uiState.value.currentQuestionIndex)

        // Complete all remaining questions & submit
        for (i in 3 until questions.size) {
            repository.saveAnswerImmediate(QuestionnaireType.DISC_BIG5, questions[i].id, 4, i)
        }
        val submitResult = repository.submitAssessment(QuestionnaireType.DISC_BIG5)
        assertTrue(submitResult.isSuccess)
        assertTrue(submitResult.getOrNull()!!.isSubmitted)
        assertEquals(EngagementStage.ANALYSE, repository.engagementFlow.first()?.stage)

        // Outbox has pending ASSESSMENT_SESSION + ENGAGEMENT items
        val pending = database.syncOutboxDao().getPendingItemsOnce()
        assertTrue(pending.any { it.entityType == "ASSESSMENT_SESSION" })
        assertTrue(pending.any { it.entityType == "ENGAGEMENT" })
    }
}
