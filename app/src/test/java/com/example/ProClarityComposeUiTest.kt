package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.hasTestTag
import com.example.ui.catalog.ServiceCatalogScreen
import com.example.ui.catalog.ServiceCatalogViewModel
import com.example.ui.playbook.SectorPlaybookScreen
import com.example.ui.playbook.SectorPlaybookViewModel
import com.example.ui.recommender.TierRecommenderScreen
import com.example.ui.recommender.TierRecommenderViewModel
import com.example.ui.sponsor.SponsorCalculatorScreen
import com.example.ui.sponsor.SponsorCalculatorViewModel
import com.example.ui.theme.ProClarityTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ProClarityComposeUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun serviceCatalog_rendersAllSectionsWithUniqueLazyColumnKeys() {
        val viewModel = ServiceCatalogViewModel()
        composeRule.setContent {
            ProClarityTheme {
                ServiceCatalogScreen(
                    viewModel = viewModel,
                    onOpenRecommender = {},
                    onOpenSponsorWithPreset = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("service_catalog_list").assertIsDisplayed()
        composeRule.onNodeWithTag("catalog_card_tier_modest").assertIsDisplayed()

        // Scroll through À La Carte, Organisational, and Sponsorship items to ensure unique keys
        composeRule.onNodeWithTag("service_catalog_list")
            .performScrollToNode(hasTestTag("catalog_card_mod_branding_kit"))
        composeRule.onNodeWithTag("catalog_card_mod_branding_kit").assertIsDisplayed()

        composeRule.onNodeWithTag("service_catalog_list")
            .performScrollToNode(hasTestTag("catalog_card_org_strategic_advisory"))
        composeRule.onNodeWithTag("catalog_card_org_strategic_advisory").assertIsDisplayed()

        composeRule.onNodeWithTag("service_catalog_list")
            .performScrollToNode(hasTestTag("catalog_card_sponsor_founding_regional"))
        composeRule.onNodeWithTag("catalog_card_sponsor_founding_regional").assertIsDisplayed()
    }

    @Test
    fun tierRecommender_updatesRecommendationOnSelection() {
        val viewModel = TierRecommenderViewModel()
        composeRule.setContent {
            ProClarityTheme {
                TierRecommenderScreen(
                    viewModel = viewModel,
                    onExploreCatalog = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("exp_chip_C_SUITE_BESPOKE").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tier_recommender_list")
            .performScrollToNode(hasTestTag("recommended_result_card"))
        composeRule.onNodeWithText("PREMIUM Tier (8+ yrs / 15+ C-suite bespoke)").assertIsDisplayed()
    }

    @Test
    fun sectorPlaybook_switchesSectorsCleanlyWithUniqueKeys() {
        val viewModel = SectorPlaybookViewModel()
        composeRule.setContent {
            ProClarityTheme {
                SectorPlaybookScreen(viewModel = viewModel)
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("playbook_card_sector_energy").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sector_playbook_list")
            .performScrollToNode(
                androidx.compose.ui.test.hasText(
                    "Technical-to-executive transition",
                    substring = true
                )
            )
        composeRule.onNodeWithText("Technical-to-executive transition", substring = true)
            .assertIsDisplayed()
    }

    @Test
    fun sponsorCalculator_presetChipsWorkedExampleAndMouFlow() {
        val viewModel = SponsorCalculatorViewModel()
        composeRule.setContent {
            ProClarityTheme {
                SponsorCalculatorScreen(viewModel = viewModel)
            }
        }
        composeRule.waitForIdle()

        // Default Pathfinder preset = ₦7,500,000
        composeRule.onNodeWithTag("sponsor_total_naira").assertTextEquals("₦7,500,000")

        // Select Catalyst preset = ₦9,250,000
        composeRule.onNodeWithTag("preset_chip_sponsor_catalyst").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sponsor_total_naira").assertTextEquals("₦9,250,000")

        // Verify worked example counts reflected in UI
        viewModel.setCounts(modest = 100, pro = 50, premium = 20, workshops = 0)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sponsor_total_naira").assertTextEquals("₦25,250,000")
        composeRule.onNodeWithTag("sponsor_total_usd")
            .assertTextEquals("Indicative ~\$18,648 USD (@ ₦1,354/$1)")

        // Trigger Request Cohort MOU flow
        composeRule.onNodeWithTag("sponsor_calculator_list")
            .performScrollToNode(hasTestTag("request_cohort_mou_button"))
        composeRule.onNodeWithTag("request_cohort_mou_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("mou_org_input").performScrollTo().performTextInput("Lagos Tech Trust")
        composeRule.onNodeWithTag("mou_contact_input").performScrollTo().performTextInput("Tunde Bakare")
        composeRule.onNodeWithTag("mou_email_input").performScrollTo().performTextInput("tunde@lagostech.org")
        composeRule.onNodeWithTag("mou_submit_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("mou_draft_summary_title").assertIsDisplayed()
    }
}
