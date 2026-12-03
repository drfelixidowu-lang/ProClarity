package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.SavedStateHandle
import androidx.test.core.app.ApplicationProvider
import com.example.data.OfflineOnboardingRepository
import com.example.data.local.ProClarityDatabase
import com.example.data.sync.NoOpSyncScheduler
import com.example.ui.assessment.AssessmentRunnerScreen
import com.example.ui.assessment.AssessmentRunnerViewModel
import com.example.ui.intake.OnboardingIntakeScreen
import com.example.ui.intake.OnboardingIntakeViewModel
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
class OfflineIntakeAndAssessmentUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var database: ProClarityDatabase
    private lateinit var repository: OfflineOnboardingRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = ProClarityDatabase.createInMemory(context)
        repository = OfflineOnboardingRepository(database, NoOpSyncScheduler())
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun onboardingIntake_savesRolesMarketsAndUpdatesSyncBadge() {
        val viewModel = OnboardingIntakeViewModel(repository, SavedStateHandle())
        composeRule.setContent {
            ProClarityTheme {
                OnboardingIntakeScreen(
                    viewModel = viewModel,
                    onStartAssessment = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("onboarding_intake_list")
            .performScrollToNode(hasTestTag("intake_role_input"))
        composeRule.onNodeWithTag("intake_role_input").performTextInput("Strategy Lead")
        composeRule.onNodeWithTag("intake_add_role_button").performClick()

        composeRule.onNodeWithTag("onboarding_intake_list")
            .performScrollToNode(hasTestTag("market_chip_UK"))
        composeRule.onNodeWithTag("market_chip_UK").performClick()

        composeRule.onNodeWithTag("onboarding_intake_list")
            .performScrollToNode(hasTestTag("intake_save_button"))
        composeRule.onNodeWithTag("intake_save_button").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule
                .onAllNodes(hasTestTag("intake_saved_banner"))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.onNodeWithTag("onboarding_intake_list")
            .performScrollToNode(hasTestTag("intake_saved_banner"))
        composeRule.onNodeWithTag("intake_saved_banner").assertIsDisplayed()

        composeRule.onNodeWithTag("onboarding_intake_list")
            .performScrollToNode(hasTestTag("intake_header_card"))
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule
                .onAllNodes(androidx.compose.ui.test.hasText("1 queued"), useUnmergedTree = true)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.onNodeWithTag("intake_sync_badge", useUnmergedTree = true)
            .assertTextEquals("1 queued")
    }

    @Test
    fun assessmentRunner_persistsAnswersAndTransitionsToAnalyseOnSubmit() {
        val viewModel = AssessmentRunnerViewModel(repository, SavedStateHandle())
        composeRule.setContent {
            ProClarityTheme {
                AssessmentRunnerScreen(
                    viewModel = viewModel,
                    onOpenIntake = {}
                )
            }
        }
        composeRule.waitForIdle()

        // Answer all 8 DISC_BRIEF questions on tap
        repeat(8) {
            composeRule.onNodeWithTag("assessment_runner_list")
                .performScrollToNode(hasTestTag("likert_option_4"))
            composeRule.onNodeWithTag("likert_option_4").performClick()
            composeRule.waitForIdle()
        }

        composeRule.onNodeWithTag("assessment_runner_list")
            .performScrollToNode(hasTestTag("assessment_progress_text"))
        composeRule.onNodeWithTag("assessment_progress_text").assertTextEquals("8/8 (100%)")

        composeRule.onNodeWithTag("assessment_runner_list")
            .performScrollToNode(hasTestTag("assessment_submit_button"))
        composeRule.onNodeWithTag("assessment_submit_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("assessment_runner_list")
            .performScrollToNode(hasTestTag("assessment_analyse_summary_card"))
        composeRule.onNodeWithTag("assessment_engagement_stage_label")
            .assertTextEquals("Engagement state: ANALYSE")
        composeRule.onNodeWithText("Ready for ANALYSE Stage").assertIsDisplayed()
    }
}
