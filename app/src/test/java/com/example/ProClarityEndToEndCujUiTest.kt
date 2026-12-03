package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.LifecycleVaultRepository
import com.example.data.OfflineOnboardingRepository
import com.example.data.PractitionerCopilotRepository
import com.example.data.SponsorDashboardRepository
import com.example.data.local.AssessmentSessionEntity
import com.example.data.local.EngagementEntity
import com.example.data.local.NdpaConsentManager
import com.example.data.local.ProClarityDatabase
import com.example.data.sync.NoOpSyncScheduler
import com.example.domain.model.EngagementStage
import com.example.domain.model.QuestionnaireType
import com.example.ui.ProClarityApp
import com.example.ui.theme.ProClarityTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ProClarityEndToEndCujUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var database: ProClarityDatabase
    private lateinit var consentManager: NdpaConsentManager
    private lateinit var offlineRepository: OfflineOnboardingRepository
    private lateinit var vaultRepository: LifecycleVaultRepository
    private lateinit var copilotRepository: PractitionerCopilotRepository
    private lateinit var sponsorDashboardRepository: SponsorDashboardRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences(NdpaConsentManager.PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        database = ProClarityDatabase.createInMemory(context)
        val noOpSync = NoOpSyncScheduler()
        consentManager = NdpaConsentManager(context)
        offlineRepository = OfflineOnboardingRepository(database, noOpSync)
        vaultRepository = LifecycleVaultRepository(database, noOpSync)
        copilotRepository = PractitionerCopilotRepository(database, noOpSync)
        sponsorDashboardRepository = SponsorDashboardRepository(database)
    }

    @After
    fun teardown() {
        database.close()
    }

    private fun launchFullApp() {
        composeRule.setContent {
            ProClarityTheme {
                ProClarityApp(
                    offlineRepositoryOverride = offlineRepository,
                    vaultRepositoryOverride = vaultRepository,
                    copilotRepositoryOverride = copilotRepository,
                    sponsorDashboardRepositoryOverride = sponsorDashboardRepository,
                    ndpaConsentManagerOverride = consentManager,
                    databaseOverride = database
                )
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun cujA_blocksAccessUntilNdpa2023ConsentIsAccepted() {
        launchFullApp()

        // Main app navigation & Service Catalog must be strictly blocked before NDPA consent
        composeRule.onNodeWithTag("ndpa_consent_gate_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_catalog").assertDoesNotExist()
        composeRule.onNodeWithTag("service_catalog_list").assertDoesNotExist()

        // Attempting to proceed without accepting the mandatory NDPA 2023 checkbox shows error
        composeRule.onNodeWithTag("ndpa_consent_list")
            .performScrollToNode(hasTestTag("ndpa_bottom_spacer"))
        composeRule.onNodeWithTag("ndpa_consent_accept_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("ndpa_consent_list")
            .performScrollToNode(hasTestTag("ndpa_consent_error"))
        composeRule.onNodeWithTag("ndpa_consent_error").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_catalog").assertDoesNotExist()

        // Accept mandatory NDPA 2023 consent (+ optional outcome benchmark consent) and unlock app
        composeRule.onNodeWithTag("ndpa_consent_list")
            .performScrollToNode(hasTestTag("ndpa_consent_controls_card"))
        composeRule.onNodeWithTag("ndpa_consent_primary_checkbox").performClick()
        composeRule.onNodeWithTag("ndpa_consent_outcomes_checkbox").performClick()

        composeRule.onNodeWithTag("ndpa_consent_list")
            .performScrollToNode(hasTestTag("ndpa_bottom_spacer"))
        composeRule.onNodeWithTag("ndpa_consent_accept_button").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule
                .onAllNodes(hasTestTag("service_catalog_list"))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.onNodeWithTag("ndpa_consent_gate_screen").assertDoesNotExist()
        composeRule.onNodeWithTag("nav_catalog").assertIsDisplayed()
        composeRule.onNodeWithTag("service_catalog_list")
            .performScrollToNode(hasTestTag("catalog_card_tier_modest"))
        composeRule.onNodeWithTag("catalog_card_tier_modest").assertIsDisplayed()
        assertTrue(consentManager.consentState.value.isConsentAccepted)
        assertTrue(consentManager.consentState.value.outcomeBenchmarkConsent)
    }

    @Test
    fun cujB_customSponsorshipCohortCalculationInSponsorCalculator() {
        consentManager.acceptConsent(outcomeBenchmarkConsent = true)
        launchFullApp()

        composeRule.onNodeWithTag("nav_sponsor").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule
                .onAllNodes(hasTestTag("sponsor_calculator_list"))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        // Start from Catalyst preset (50 PRO = ₦9,250,000), then customize across counters
        composeRule.onNodeWithTag("sponsor_calculator_list")
            .performScrollToNode(hasTestTag("sponsor_preset_row"))
        composeRule.onNodeWithTag("sponsor_preset_row")
            .performScrollToNode(hasTestTag("preset_chip_sponsor_catalyst"))
        composeRule.onNodeWithTag("preset_chip_sponsor_catalyst").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sponsor_total_naira").assertTextEquals("₦9,250,000")

        // +1 MODEST (+₦75,000 -> ₦9,325,000)
        composeRule.onNodeWithTag("sponsor_calculator_list")
            .performScrollToNode(hasTestTag("counter_modest_plus"))
        composeRule.onNodeWithTag("counter_modest_plus").performClick()

        // +1 PRO (+₦185,000 -> ₦9,510,000)
        composeRule.onNodeWithTag("sponsor_calculator_list")
            .performScrollToNode(hasTestTag("counter_pro_plus"))
        composeRule.onNodeWithTag("counter_pro_plus").performClick()

        // +1 PREMIUM (+₦425,000 -> ₦9,935,000)
        composeRule.onNodeWithTag("sponsor_calculator_list")
            .performScrollToNode(hasTestTag("counter_premium_plus"))
        composeRule.onNodeWithTag("counter_premium_plus").performClick()

        composeRule.onNodeWithTag("sponsor_calculator_list")
            .performScrollToNode(hasTestTag("sponsor_total_naira"))
        composeRule.onNodeWithTag("sponsor_total_naira").assertTextEquals("₦9,935,000")
        composeRule.onNodeWithTag("sponsor_total_usd")
            .assertTextEquals("Indicative ~\$7,338 USD (@ ₦1,354/$1)")
        composeRule.onNodeWithTag("sponsor_beneficiaries_count")
            .assertTextEquals("53 seats · 0 workshops")

        // Generate custom Cohort MOU brief
        composeRule.onNodeWithTag("sponsor_calculator_list")
            .performScrollToNode(hasTestTag("request_cohort_mou_button"))
        composeRule.onNodeWithTag("request_cohort_mou_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("mou_org_input").performScrollTo().performTextInput("Abuja Talent Endowment")
        composeRule.onNodeWithTag("mou_contact_input").performScrollTo().performTextInput("Ngozi Ibe")
        composeRule.onNodeWithTag("mou_email_input").performScrollTo().performTextInput("ngozi@abujatalent.ng")
        composeRule.onNodeWithTag("mou_submit_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("mou_draft_summary_title").assertIsDisplayed()
    }

    @Test
    fun cujC_completesOfflineAssessmentFlowAndTransitionsToAnalyse() {
        consentManager.acceptConsent(outcomeBenchmarkConsent = true)
        launchFullApp()

        composeRule.onNodeWithTag("nav_assess").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule
                .onAllNodes(hasTestTag("assessment_runner_list"))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        // Complete all 8 DISC_BRIEF answers, persisting each tap to Room immediately
        repeat(8) { step ->
            composeRule.onNodeWithTag("assessment_runner_list")
                .performScrollToNode(hasTestTag("likert_option_4"))
            composeRule.onNodeWithTag("likert_option_4").performClick()
            composeRule.waitForIdle()
            if (step < 7) {
                composeRule.onNodeWithTag("assessment_runner_list")
                    .performScrollToNode(hasTestTag("question_counter_label"))
                composeRule.waitUntil(timeoutMillis = 5_000) {
                    composeRule
                        .onAllNodes(hasText("Prompt ${step + 2} of 8"))
                        .fetchSemanticsNodes()
                        .isNotEmpty()
                }
            }
        }

        composeRule.onNodeWithTag("assessment_runner_list")
            .performScrollToNode(hasTestTag("assessment_submit_button"))
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule
                .onAllNodes(hasText("Submit & Transition to ANALYSE"))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeRule.onNodeWithTag("assessment_runner_list")
            .performScrollToNode(hasTestTag("assessment_progress_text"))
        composeRule.onNodeWithTag("assessment_progress_text").assertTextEquals("8/8 (100%)")

        val persistedSession = runBlocking {
            database.assessmentSessionDao().getSessionOnce(
                AssessmentSessionEntity.sessionIdFor(
                    EngagementEntity.DEFAULT_ENGAGEMENT_ID,
                    QuestionnaireType.DISC_BRIEF
                )
            )
        }
        assertNotNull(persistedSession)
        assertEquals(8, persistedSession!!.answers.size)

        // Submit and confirm stage transitions to ANALYSE
        composeRule.onNodeWithTag("assessment_runner_list")
            .performScrollToNode(hasTestTag("assessment_submit_button"))
        composeRule.onNodeWithTag("assessment_submit_button").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule
                .onAllNodes(hasTestTag("assessment_analyse_summary_card"))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.onNodeWithTag("assessment_engagement_stage_label")
            .assertTextEquals("Engagement state: ANALYSE")

        runBlocking {
            val updatedEngagement = database.engagementDao().getEngagementOnce(EngagementEntity.DEFAULT_ENGAGEMENT_ID)
            assertEquals(EngagementStage.ANALYSE, updatedEngagement?.stage)
            val outboxItems = database.syncOutboxDao().getPendingItemsOnce()
            assertTrue(outboxItems.any { it.entityType == "ASSESSMENT_SESSION" })
        }
    }

    @Test
    fun cujD_verifiesLockedVsQaApprovedDeliverablesInVault() {
        consentManager.acceptConsent(outcomeBenchmarkConsent = true)
        launchFullApp()

        composeRule.onNodeWithTag("nav_tracker").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule
                .onAllNodes(hasTestTag("tracker_open_vault_button"))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeRule.onNodeWithTag("tracker_open_vault_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule
                .onAllNodes(hasText("5 files"))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        // 1) QA-approved deliverable (qaApprovedBy != null) can be downloaded and viewed offline
        composeRule.onNodeWithTag("deliverable_vault_list")
            .performScrollToNode(hasTestTag("deliverable_download_deliv_psychometric_pdf"))
        composeRule.onNodeWithTag("deliverable_download_deliv_psychometric_pdf").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule
                .onAllNodes(hasTestTag("deliverable_view_deliv_psychometric_pdf"))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.onNodeWithTag("deliverable_vault_list")
            .performScrollToNode(hasTestTag("deliverable_view_deliv_psychometric_pdf"))
        composeRule.onNodeWithTag("deliverable_view_deliv_psychometric_pdf").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule
                .onAllNodes(hasTestTag("vault_offline_viewer_sheet"))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.onNodeWithTag("vault_offline_viewer_sheet").assertIsDisplayed()
        composeRule.onNodeWithText("Close").performScrollTo().performClick()
        composeRule.waitForIdle()

        // 2) Unapproved deliverable (qaApprovedBy == null) remains strictly locked under QA review
        composeRule.onNodeWithTag("deliverable_vault_list")
            .performScrollToNode(hasTestTag("deliverable_card_deliv_linkedin_banner_asset"))
        composeRule.onNodeWithTag("deliverable_locked_banner_deliv_linkedin_banner_asset")
            .assertIsDisplayed()
        composeRule.onNodeWithTag("deliverable_download_deliv_linkedin_banner_asset")
            .assertDoesNotExist()
        composeRule.onNodeWithTag("deliverable_view_deliv_linkedin_banner_asset")
            .assertDoesNotExist()
    }
}
