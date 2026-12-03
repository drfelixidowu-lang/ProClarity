package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.LifecycleVaultRepository
import com.example.data.PractitionerCopilotRepository
import com.example.data.SponsorDashboardRepository
import com.example.data.local.ProClarityDatabase
import com.example.data.local.SponsorCohortAggregateEntity
import com.example.data.sync.NoOpSyncScheduler
import com.example.domain.copilot.PromptTemplateRegistry
import com.example.domain.model.ClientContextForPrompt
import com.example.domain.model.CopilotServiceTrack
import com.example.domain.model.PiiRedactionConfig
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
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PractitionerCopilotAndSponsorDashboardTest {

    private lateinit var context: Context
    private lateinit var database: ProClarityDatabase
    private lateinit var copilotRepository: PractitionerCopilotRepository
    private lateinit var vaultRepository: LifecycleVaultRepository
    private lateinit var sponsorDashboardRepository: SponsorDashboardRepository
    private lateinit var vaultDir: File

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        database = ProClarityDatabase.createInMemory(context)
        val noOpSync = NoOpSyncScheduler()
        copilotRepository = PractitionerCopilotRepository(database, noOpSync)
        vaultRepository = LifecycleVaultRepository(database, noOpSync)
        sponsorDashboardRepository = SponsorDashboardRepository(database)
        vaultDir = File(context.cacheDir, "copilot_vault_${System.nanoTime()}").apply { mkdirs() }
    }

    @After
    fun teardown() {
        database.close()
        vaultDir.deleteRecursively()
    }

    @Test
    fun promptTemplateRegistry_coversAllFourTracksWithZeroHallucinationAndStatutoryFlags() {
        val modest = PromptTemplateRegistry.templatesForTrack(CopilotServiceTrack.MODEST)
        val pro = PromptTemplateRegistry.templatesForTrack(CopilotServiceTrack.PRO)
        val premium = PromptTemplateRegistry.templatesForTrack(CopilotServiceTrack.PREMIUM)
        val org = PromptTemplateRegistry.templatesForTrack(CopilotServiceTrack.ORGANISATIONAL)

        assertEquals(6, modest.size)
        assertEquals(6, pro.size)
        assertEquals(7, premium.size)
        assertEquals(4, org.size)

        val sampleContext = ClientContextForPrompt(
            clientAlias = "Candidate NG-418",
            realFullName = "Tunde Babatunde",
            email = "tunde.b@example.ng",
            phone = "+234 803 111 2233",
            currentEmployer = "Meridian Logistics Ltd",
            statutoryReference = "RC-9988771 / TIN-10293847",
            targetMarkets = listOf("NG", "UK", "AE"),
            targetRoles = listOf("COO", "Compliance Director"),
            psychometricSummary = "Tunde Babatunde scored High-D; contact +234 803 111 2233.",
            cvHighlights = "Led Meridian Logistics Ltd statutory filings (TIN-10293847).",
            sectorComplianceScope = "CAC, NRS 2026 RC/NIN TIN alignment, NSITF, PENCOM, ITF, NDPC"
        )

        val orgPayload = PromptTemplateRegistry.assemblePrompt(
            templateId = "org_compliance_checklists",
            context = sampleContext,
            redactionConfig = PiiRedactionConfig(
                redactFullName = true,
                redactContactDetails = true,
                redactCurrentEmployer = true,
                redactStatutoryIds = true
            )
        )

        assertTrue(orgPayload.requiresStatutoryDisclaimer)
        assertTrue(orgPayload.systemPrompt.contains("ZERO-HALLUCINATION PROTOCOL"))
        assertTrue(orgPayload.systemPrompt.contains("REQUIRES LICENSED LEGAL / TAX SIGN-OFF"))
        assertFalse(orgPayload.userPayload.contains("Tunde"))
        assertFalse(orgPayload.userPayload.contains("tunde.b@example.ng"))
        assertFalse(orgPayload.userPayload.contains("+234 803 111 2233"))
        assertFalse(orgPayload.userPayload.contains("Meridian Logistics Ltd"))
        assertFalse(orgPayload.userPayload.contains("TIN-10293847"))
        assertTrue(orgPayload.userPayload.contains("[CLIENT_NAME_REDACTED]"))
        assertTrue(orgPayload.userPayload.contains("[EMAIL_REDACTED]"))
    }

    @Test
    fun practitionerQueue_sortsBySlaAndSignOffUnlocksClientDeliverableVault() = runBlocking {
        copilotRepository.ensureQueueSeeded()
        val queue = copilotRepository.queueSortedBySlaFlow.first()
        assertEquals(5, queue.size)

        // Verify strict ascending SLA deadline sorting
        for (i in 0 until queue.size - 1) {
            assertTrue(queue[i].slaDeadlineEpochMs <= queue[i + 1].slaDeadlineEpochMs)
        }

        // First urgent item links to deliv_linkedin_banner_asset (initially locked under QA review)
        val urgentItem = queue.first()
        assertEquals("deliv_linkedin_banner_asset", urgentItem.linkedDeliverableId)
        val beforeRelease = vaultRepository.downloadDeliverableAuthenticated(
            deliverableId = "deliv_linkedin_banner_asset",
            authSessionToken = "client_token",
            vaultDirectory = vaultDir
        )
        assertTrue(beforeRelease.isFailure)

        // Assemble redacted prompt and Sign Off & Release to Client Vault
        val assembled = copilotRepository.assemblePromptPayload(
            queueId = urgentItem.id,
            templateId = urgentItem.selectedTemplateId,
            redactionConfig = PiiRedactionConfig()
        )
        assertTrue(assembled.isSuccess)

        val releaseResult = copilotRepository.signOffAndReleaseToClientVault(
            queueId = urgentItem.id,
            practitionerName = "Dr. Chidi Nwosu",
            finalDraftContent = "Final QA-approved Executive LinkedIn Custom Banner copy & 1584x396 spec."
        )
        assertTrue(releaseResult.isSuccess)
        val released = releaseResult.getOrThrow()
        assertEquals("Dr. Chidi Nwosu", released.qaApprovedBy)
        assertNotNull(released.qaApprovedEpoch)

        val updatedQueueItem = copilotRepository.queueSortedBySlaFlow.first().first { it.id == urgentItem.id }
        assertEquals("Dr. Chidi Nwosu", updatedQueueItem.qaApprovedBy)
        assertNotNull(updatedQueueItem.qaApprovedEpoch)

        // Now Client Vault MUST unlock deliv_linkedin_banner_asset for authenticated download!
        val afterRelease = vaultRepository.downloadDeliverableAuthenticated(
            deliverableId = "deliv_linkedin_banner_asset",
            authSessionToken = "client_token",
            vaultDirectory = vaultDir
        )
        assertTrue(afterRelease.isSuccess)
        assertFalse(afterRelease.getOrThrow().isLockedForQa)

        val outbox = database.syncOutboxDao().getPendingItemsOnce()
        assertEquals(1, outbox.count { it.entityType == "PRACTITIONER_QA_RELEASE" })
    }

    @Test
    fun sponsorDashboardRepository_enforcesNdpaPrivacyWithNoIndividualPiiCvsOrPsychometrics() = runBlocking {
        // Structural repository-layer verification: SponsorDashboardRepository holds NO UserProfileDao, AssessmentSessionDao, or PractitionerQueueDao
        val fieldTypes = SponsorDashboardRepository::class.java.declaredFields.map { it.type.simpleName }
        assertFalse(fieldTypes.contains("UserProfileDao"))
        assertFalse(fieldTypes.contains("AssessmentSessionDao"))
        assertFalse(fieldTypes.contains("PractitionerQueueDao"))
        assertFalse(fieldTypes.contains("DeliverableDao"))

        copilotRepository.ensureQueueSeeded()
        sponsorDashboardRepository.ensureCohortsSeeded()
        val summaries = sponsorDashboardRepository.cohortSummariesFlow.first()
        assertEquals(3, summaries.size)

        val pathfinder = summaries.first { it.cohortId == "cohort_pathfinder_lagos_2026" }
        assertEquals(100, pathfinder.totalEnrolled)
        assertEquals(62.0f, pathfinder.averageCompletionPercent, 0.1f)
        assertEquals(4.7, pathfinder.csatAverage, 0.05)
        assertEquals(68, pathfinder.npsScore) // (46 - 4) * 100 / 62 = 67.74 -> 68
        assertEquals(100f, pathfinder.genderBreakdown.sumOf { it.percentage.toDouble() }.toFloat(), 0.2f)
        assertEquals(100f, pathfinder.locationBreakdown.sumOf { it.percentage.toDouble() }.toFloat(), 0.2f)

        // Ensure zero individual names, CV file names, or psychometric summaries appear in Sponsor output
        val serializedSummaries = summaries.joinToString("\n")
        assertFalse(serializedSummaries.contains("Adebayo Ogunleye"))
        assertFalse(serializedSummaries.contains("Chidinma Okafor"))
        assertFalse(serializedSummaries.contains(".pdf", ignoreCase = true))
        assertFalse(serializedSummaries.contains(".docx", ignoreCase = true))
        assertFalse(serializedSummaries.contains("High-D"))

        // Verify NDPA small-cell k-anonymity guard suppresses counts < 3
        database.sponsorCohortAggregateDao().upsertCohorts(
            listOf(
                SponsorCohortAggregateEntity(
                    cohortId = "cohort_small_cell_test",
                    cohortName = "Small Cell Check",
                    sponsorOrganisation = "Test Org",
                    tierMixSummary = "10 MODEST",
                    totalEnrolled = 10,
                    onboardedCount = 2,
                    inProgressCount = 3,
                    completedCount = 5,
                    csatSum = 24.0,
                    npsPromotersCount = 4,
                    npsPassivesCount = 1,
                    npsDetractorsCount = 0,
                    surveyResponseCount = 5,
                    ninetyDayInterviewConversionAvg = 50.0,
                    sixMonthPlacementPercent = 60.0,
                    sixMonthRetentionPercent = 80.0,
                    femaleCount = 8,
                    maleCount = 2,
                    undisclosedGenderCount = 0,
                    lagosCount = 8,
                    abujaCount = 2,
                    riversCount = 0,
                    ukCount = 0,
                    usCount = 0,
                    uaeCount = 0,
                    employedNewRoleCount = 5,
                    promotedCount = 1,
                    retainedExpandedCount = 2,
                    interviewingCount = 2,
                    updatedAtEpochMs = System.currentTimeMillis() + 10_000L
                )
            )
        )
        val smallCellSummary = sponsorDashboardRepository.cohortSummariesFlow.first()
            .first { it.cohortId == "cohort_small_cell_test" }
        assertEquals(0, smallCellSummary.genderBreakdown.first { it.label == "Male" }.count)
        assertEquals(0, smallCellSummary.locationBreakdown.first { it.regionLabel == "Abuja FCT" }.count)
    }
}
