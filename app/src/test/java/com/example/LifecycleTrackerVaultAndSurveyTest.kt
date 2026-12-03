package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.LifecycleTimelineSeed
import com.example.data.LifecycleVaultRepository
import com.example.data.local.ProClarityDatabase
import com.example.data.sync.NoOpSyncScheduler
import com.example.domain.model.DeliverableType
import com.example.domain.model.EmploymentOutcomeStatus
import com.example.domain.model.EngagementStage
import com.example.domain.model.MilestoneStatus
import com.example.domain.model.StrategyCallDuration
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LifecycleTrackerVaultAndSurveyTest {

    private lateinit var context: Context
    private lateinit var database: ProClarityDatabase
    private lateinit var repository: LifecycleVaultRepository
    private lateinit var vaultDir: File

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        database = ProClarityDatabase.createInMemory(context)
        repository = LifecycleVaultRepository(database, NoOpSyncScheduler())
        vaultDir = File(context.cacheDir, "test_vault_${System.nanoTime()}").apply { mkdirs() }
    }

    @After
    fun teardown() {
        database.close()
        vaultDir.deleteRecursively()
    }

    @Test
    fun timelines_haveEightIndividualAndSevenOrganisationalStagesWithSlaBadges() {
        val individual = LifecycleTimelineSeed.buildIndividualMilestones(
            currentStage = EngagementStage.ANALYSE,
            hasBooking = false,
            hasApprovedDeliverables = true,
            hasSurvey = false
        )
        assertEquals(8, individual.size)
        assertEquals("Day 1 (24h)", individual.first().slaWindow)
        assertEquals("Day 10 / 90d / 6m", individual.last().slaWindow)
        assertTrue(individual.all { it.slaCountdownLabel.isNotBlank() && it.description.isNotBlank() })
        assertEquals(MilestoneStatus.IN_PROGRESS, individual[3].status) // step 4 active on ANALYSE without booking

        val organisational = LifecycleTimelineSeed.buildOrganisationalMilestones(activeStep = 3)
        assertEquals(7, organisational.size)
        assertEquals(MilestoneStatus.COMPLETED, organisational[0].status)
        assertEquals(MilestoneStatus.COMPLETED, organisational[1].status)
        assertEquals(MilestoneStatus.IN_PROGRESS, organisational[2].status)
        assertTrue(organisational.all { it.slaCountdownLabel.isNotBlank() && it.description.isNotBlank() })
    }

    @Test
    fun deliverableVault_strictlyLocksUnapprovedDeliverablesUntilQaSignedOff() = runBlocking {
        repository.ensureDeliverablesSeeded()
        val deliverables = repository.deliverablesFlow.first()
        assertEquals(5, deliverables.size)

        val lockedAsset = deliverables.first { it.id == "deliv_linkedin_banner_asset" }
        assertNull(lockedAsset.qaApprovedBy)
        assertTrue(lockedAsset.isLockedForQa)

        // Attempt download & view while qaApprovedBy == null -> MUST FAIL
        val downloadLockedResult = repository.downloadDeliverableAuthenticated(
            deliverableId = lockedAsset.id,
            authSessionToken = "valid_session_token",
            vaultDirectory = vaultDir
        )
        assertTrue(downloadLockedResult.isFailure)
        assertTrue(
            downloadLockedResult.exceptionOrNull()?.message.orEmpty()
                .contains("In Practitioner Quality Review")
        )

        val viewLockedResult = repository.verifyCanViewDeliverable(lockedAsset.id)
        assertTrue(viewLockedResult.isFailure)
        assertTrue(
            viewLockedResult.exceptionOrNull()?.message.orEmpty()
                .contains("In Practitioner Quality Review")
        )

        // Attempt download on QA-approved item with blank auth token -> MUST FAIL with SecurityException
        val approvedPdf = deliverables.first { it.id == "deliv_psychometric_pdf" }
        assertNotNull(approvedPdf.qaApprovedBy)
        assertFalse(approvedPdf.isLockedForQa)

        val unauthResult = repository.downloadDeliverableAuthenticated(
            deliverableId = approvedPdf.id,
            authSessionToken = "   ",
            vaultDirectory = vaultDir
        )
        assertTrue(unauthResult.isFailure)
        assertTrue(unauthResult.exceptionOrNull() is SecurityException)

        // Sign off QA on the locked design asset, then download & verify offline file
        repository.approveDeliverableQa(lockedAsset.id, "Amaka Eze (Senior Strategist)")
        val unlockedResult = repository.downloadDeliverableAuthenticated(
            deliverableId = lockedAsset.id,
            authSessionToken = "valid_session_token",
            vaultDirectory = vaultDir
        )
        assertTrue(unlockedResult.isSuccess)
        val downloaded = unlockedResult.getOrThrow()
        assertFalse(downloaded.isLockedForQa)
        assertTrue(downloaded.isDownloadedOffline)
        assertTrue(File(downloaded.localFilePath!!).exists())

        val canView = repository.verifyCanViewDeliverable(lockedAsset.id)
        assertTrue(canView.isSuccess)
    }

    @Test
    fun deliverableVault_supportsPdfDocxChecklistAndDesignAssetTypes() = runBlocking {
        repository.ensureDeliverablesSeeded()
        val categories = repository.deliverablesFlow.first().map { it.category }.toSet()
        assertEquals(
            setOf(
                DeliverableType.PDF_REPORT,
                DeliverableType.DOCX_CV,
                DeliverableType.LINKEDIN_CHECKLIST,
                DeliverableType.DESIGN_ASSET
            ),
            categories
        )
    }

    @Test
    fun strategyCallBookings_persistTierDurationsAndEnqueueSyncOutbox() = runBlocking {
        val modestCall = repository.bookStrategyCall(
            duration = StrategyCallDuration.MIN_30,
            dateLabel = "Mon · Day 7",
            timeSlotLabel = "09:00 WAT",
            practitionerName = "Amaka Eze · Senior Career Strategist",
            agendaNotes = "CV mark-up review"
        )
        val proCall = repository.bookStrategyCall(
            duration = StrategyCallDuration.MIN_60,
            dateLabel = "Tue · Day 8",
            timeSlotLabel = "11:30 WAT",
            practitionerName = "Dr. Chidi Nwosu · Lead Psychometrician",
            agendaNotes = "DISC + Big Five briefing"
        )
        val premiumCall = repository.bookStrategyCall(
            duration = StrategyCallDuration.MIN_120,
            dateLabel = "Thu · Day 9",
            timeSlotLabel = "14:00 WAT",
            practitionerName = "Tunde Adebayo · Executive Advisory Partner",
            agendaNotes = "3-5 yr Career RoadMap"
        )

        assertEquals(30, modestCall.durationMinutes)
        assertEquals(60, proCall.durationMinutes)
        assertEquals(120, premiumCall.durationMinutes)

        val storedBookings = repository.bookingsFlow.first()
        assertEquals(3, storedBookings.size)

        val outboxItems = database.syncOutboxDao().getPendingItemsOnce()
        assertEquals(3, outboxItems.count { it.entityType == "STRATEGY_CALL_BOOKING" })
    }

    @Test
    fun outcomeSurvey_requiresExplicitConsentAndPersistsMetricsToRoomAndOutbox() = runBlocking {
        val rejected = repository.submitOutcomeSurvey(
            day10CsatScore = 5,
            day10NpsScore = 10,
            ninetyDayInterviewConversionPercent = 75,
            sixMonthStatus = EmploymentOutcomeStatus.EMPLOYED_NEW_ROLE,
            consentGranted = false,
            commentary = "Strong interview callbacks"
        )
        assertTrue(rejected.isFailure)
        assertNull(repository.latestSurveyFlow.first())

        val accepted = repository.submitOutcomeSurvey(
            day10CsatScore = 5,
            day10NpsScore = 9,
            ninetyDayInterviewConversionPercent = 65,
            sixMonthStatus = EmploymentOutcomeStatus.PROMOTED_INTERNALLY,
            consentGranted = true,
            commentary = "Promoted to Head of Operations"
        )
        assertTrue(accepted.isSuccess)
        val saved = repository.latestSurveyFlow.first()
        assertNotNull(saved)
        assertEquals(5, saved!!.day10CsatScore)
        assertEquals(9, saved.day10NpsScore)
        assertEquals(65, saved.ninetyDayInterviewConversionPercent)
        assertEquals(EmploymentOutcomeStatus.PROMOTED_INTERNALLY, saved.sixMonthStatus)
        assertTrue(saved.consentGranted)

        val outboxItems = database.syncOutboxDao().getPendingItemsOnce()
        assertEquals(1, outboxItems.count { it.entityType == "OUTCOME_SURVEY" })
    }
}
