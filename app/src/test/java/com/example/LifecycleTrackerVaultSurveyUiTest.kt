package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.LifecycleVaultRepository
import com.example.data.OfflineOnboardingRepository
import com.example.data.local.ProClarityDatabase
import com.example.data.sync.NoOpSyncScheduler
import com.example.ui.outcome.OutcomeSurveyScreen
import com.example.ui.outcome.OutcomeSurveyViewModel
import com.example.ui.theme.ProClarityTheme
import com.example.ui.tracker.EngagementTrackerScreen
import com.example.ui.tracker.EngagementTrackerViewModel
import com.example.ui.vault.DeliverableVaultScreen
import com.example.ui.vault.DeliverableVaultViewModel
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LifecycleTrackerVaultSurveyUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var database: ProClarityDatabase
    private lateinit var onboardingRepository: OfflineOnboardingRepository
    private lateinit var vaultRepository: LifecycleVaultRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = ProClarityDatabase.createInMemory(context)
        val noOpSync = NoOpSyncScheduler()
        onboardingRepository = OfflineOnboardingRepository(database, noOpSync)
        vaultRepository = LifecycleVaultRepository(database, noOpSync)
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun engagementTracker_switchesIndividualAndOrganisationalTimelinesAndBooksCall() {
        val viewModel = EngagementTrackerViewModel(onboardingRepository, vaultRepository)
        composeRule.setContent {
            ProClarityTheme {
                EngagementTrackerScreen(
                    viewModel = viewModel,
                    onOpenVault = {},
                    onOpenSurvey = {}
                )
            }
        }
        composeRule.waitForIdle()

        // Individual 8-stage timeline (Days 1-10)
        composeRule.onNodeWithText("Individual Delivery Timeline (Days 1–10)").assertIsDisplayed()
        composeRule.onNodeWithTag("engagement_tracker_list")
            .performScrollToNode(hasTestTag("milestone_card_ind_8_followup"))
        composeRule.onNodeWithTag("milestone_card_ind_8_followup").assertIsDisplayed()

        // Switch to Organisational 7-stage timeline
        composeRule.onNodeWithTag("engagement_tracker_list")
            .performScrollToNode(hasTestTag("timeline_mode_ORGANISATIONAL"))
        composeRule.onNodeWithTag("timeline_mode_ORGANISATIONAL").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Organisational Delivery Timeline").assertIsDisplayed()
        composeRule.onNodeWithTag("engagement_tracker_list")
            .performScrollToNode(hasTestTag("milestone_card_org_7_audit"))
        composeRule.onNodeWithTag("milestone_card_org_7_audit").assertIsDisplayed()

        // Open StrategyCallBookingSheet and book a 120-min session
        composeRule.onNodeWithTag("engagement_tracker_list")
            .performScrollToNode(hasTestTag("tracker_header_card"))
        composeRule.onNodeWithTag("tracker_open_booking_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("booking_duration_120").performScrollTo().performClick()
        composeRule.onNodeWithTag("booking_confirm_button").performScrollTo().performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule
                .onAllNodes(hasTestTag("booking_confirmed_banner"))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.onNodeWithTag("booking_confirmed_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("engagement_tracker_list")
            .performScrollToNode(hasTestTag("latest_booking_card"))
        composeRule.onNodeWithText("Scheduled: 120-min Strategy Call").assertIsDisplayed()
    }

    @Test
    fun deliverableVault_locksUnapprovedAssetsAndAllowsAuthenticatedOfflineDownloadAndView() {
        val viewModel = DeliverableVaultViewModel(vaultRepository)
        composeRule.setContent {
            ProClarityTheme {
                DeliverableVaultScreen(viewModel = viewModel)
            }
        }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule
                .onAllNodes(hasText("5 files"))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        // Approved deliverable can be downloaded and viewed offline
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

        // Unapproved deliverable (qaApprovedBy == null) is locked under 'In Practitioner Quality Review'
        composeRule.onNodeWithTag("deliverable_vault_list")
            .performScrollToNode(hasTestTag("deliverable_card_deliv_linkedin_banner_asset"))
        composeRule.onNodeWithTag("deliverable_locked_banner_deliv_linkedin_banner_asset")
            .assertIsDisplayed()
        composeRule.onNodeWithTag("deliverable_download_deliv_linkedin_banner_asset")
            .assertDoesNotExist()
        composeRule.onNodeWithTag("deliverable_view_deliv_linkedin_banner_asset")
            .assertDoesNotExist()
    }

    @Test
    fun outcomeSurvey_enforcesExplicitConsentThenPersistsFollowUpMetrics() {
        val viewModel = OutcomeSurveyViewModel(vaultRepository, onboardingRepository)
        composeRule.setContent {
            ProClarityTheme {
                OutcomeSurveyScreen(viewModel = viewModel)
            }
        }
        composeRule.waitForIdle()

        // Submitting without consent shows validation error
        composeRule.onNodeWithTag("outcome_survey_list")
            .performScrollToNode(hasTestTag("survey_submit_button"))
        composeRule.onNodeWithTag("survey_submit_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("survey_error_text").assertIsDisplayed()

        // Select CSAT 4, NPS 10, 60% conversion, Retained status, grant consent, submit
        composeRule.onNodeWithTag("outcome_survey_list")
            .performScrollToNode(hasTestTag("csat_score_4"))
        composeRule.onNodeWithTag("csat_score_4").performClick()

        composeRule.onNodeWithTag("outcome_survey_list")
            .performScrollToNode(hasTestTag("nps_score_10"))
        composeRule.onNodeWithTag("nps_score_10").performClick()

        composeRule.onNodeWithTag("outcome_survey_list")
            .performScrollToNode(hasTestTag("conversion_preset_60"))
        composeRule.onNodeWithTag("conversion_preset_60").performClick()

        composeRule.onNodeWithTag("outcome_survey_list")
            .performScrollToNode(hasTestTag("status_chip_RETAINED_EXPANDED"))
        composeRule.onNodeWithTag("status_chip_RETAINED_EXPANDED").performClick()

        composeRule.onNodeWithTag("outcome_survey_list")
            .performScrollToNode(hasTestTag("survey_consent_checkbox"))
        composeRule.onNodeWithTag("survey_consent_checkbox").performClick()
        composeRule.onNodeWithTag("survey_submit_button").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule
                .onAllNodes(hasTestTag("survey_submitted_banner"))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.onNodeWithTag("survey_submitted_banner").assertIsDisplayed()
        composeRule.onNodeWithText("CSAT 4/5 · NPS 10/10 · 60%", substring = true)
            .assertIsDisplayed()
    }
}
