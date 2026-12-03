package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.PractitionerCopilotRepository
import com.example.data.SponsorDashboardRepository
import com.example.data.local.ProClarityDatabase
import com.example.data.sync.NoOpSyncScheduler
import com.example.ui.copilot.PractitionerQueueScreen
import com.example.ui.copilot.PractitionerQueueViewModel
import com.example.ui.sponsor.SponsorDashboardScreen
import com.example.ui.sponsor.SponsorDashboardViewModel
import com.example.ui.theme.ProClarityTheme
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PractitionerCopilotAndSponsorDashboardUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var database: ProClarityDatabase
    private lateinit var copilotRepository: PractitionerCopilotRepository
    private lateinit var sponsorDashboardRepository: SponsorDashboardRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = ProClarityDatabase.createInMemory(context)
        copilotRepository = PractitionerCopilotRepository(database, NoOpSyncScheduler())
        sponsorDashboardRepository = SponsorDashboardRepository(database)
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun practitionerQueueScreen_assemblesRedactedPromptAndSignsOffToVault() {
        val viewModel = PractitionerQueueViewModel(copilotRepository)
        composeRule.setContent {
            ProClarityTheme {
                PractitionerQueueScreen(
                    viewModel = viewModel,
                    onOpenClientVault = {}
                )
            }
        }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule
                .onAllNodes(hasTestTag("queue_card_pq_pro_banner"))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        // Assemble redacted zero-hallucination prompt
        composeRule.onNodeWithTag("practitioner_queue_list")
            .performScrollToNode(hasTestTag("copilot_assemble_prompt_button"))
        composeRule.onNodeWithTag("copilot_assemble_prompt_button")
            .assertIsDisplayed()
            .performClick()
        composeRule.waitForIdle()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule
                .onAllNodes(hasTestTag("copilot_assembled_payload_box"))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.onNodeWithTag("practitioner_queue_list")
            .performScrollToNode(hasTestTag("copilot_assembled_payload_box"))
        composeRule.onNodeWithText("[CLIENT_NAME_REDACTED]", substring = true).assertIsDisplayed()

        // Sign off & release to Client Vault
        composeRule.onNodeWithTag("practitioner_queue_list")
            .performScrollToNode(hasTestTag("copilot_bottom_spacer"))
        composeRule.onNodeWithTag("copilot_signoff_release_button")
            .assertIsDisplayed()
            .performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule
                .onAllNodes(hasText("QA Signed by", substring = true))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.onNodeWithTag("practitioner_queue_list")
            .performScrollToNode(hasTestTag("copilot_status_banner"))
        composeRule.onNodeWithText("QA Signed by", substring = true).assertIsDisplayed()

        composeRule.onNodeWithTag("practitioner_queue_list")
            .performScrollToNode(hasTestTag("queue_card_pq_pro_banner"))
        composeRule.onNodeWithTag("queue_card_pq_pro_banner").assertIsDisplayed()
        composeRule.onNodeWithText("Approved by Amaka Eze", substring = true).assertIsDisplayed()
    }

    @Test
    fun sponsorDashboardScreen_displaysNdpaPrivacyBannerAndAggregateCohortMetrics() {
        val viewModel = SponsorDashboardViewModel(sponsorDashboardRepository)
        composeRule.setContent {
            ProClarityTheme {
                SponsorDashboardScreen(viewModel = viewModel)
            }
        }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule
                .onAllNodes(hasTestTag("sponsor_ndpa_banner"))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeRule.onNodeWithTag("sponsor_ndpa_banner").assertIsDisplayed()
        composeRule.onNodeWithText("Individual names, CVs, and psychometric profiles are structurally withheld", substring = true)
            .assertIsDisplayed()

        composeRule.onNodeWithTag("sponsor_dashboard_list")
            .performScrollToNode(hasTestTag("sponsor_kpis_card"))
        composeRule.onNodeWithTag("kpi_csat_avg").assertIsDisplayed()
        composeRule.onNodeWithTag("kpi_nps_avg").assertIsDisplayed()

        composeRule.onNodeWithTag("sponsor_dashboard_list")
            .performScrollToNode(hasTestTag("sponsor_gender_card"))
        composeRule.onNodeWithText("Gender Percentage (Aggregate)").assertIsDisplayed()

        composeRule.onNodeWithTag("sponsor_dashboard_list")
            .performScrollToNode(hasTestTag("sponsor_location_card"))
        composeRule.onNodeWithText("Lagos State (NG)").assertIsDisplayed()

        composeRule.onNodeWithTag("sponsor_dashboard_list")
            .performScrollToNode(hasTestTag("sponsor_placement_card"))
        composeRule.onNodeWithText("6-Month Placement & Retention Indicators").assertIsDisplayed()
    }
}
