package com.example

import com.example.data.ProClarityCatalogSeed
import com.example.data.ProClarityRepository
import com.example.domain.model.CurrencyFormatter
import com.example.domain.model.ExperienceBand
import com.example.domain.model.IndividualTierId
import com.example.domain.model.OrganisationalPricingUnit
import com.example.domain.model.PrimaryGoal
import com.example.ui.sponsor.SponsorCalculatorViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProClarityCatalogAndPricingTest {

    private val repository = ProClarityRepository()

    @Test
    fun individualTiers_matchExactPricesAndDeliverables() {
        val tiers = repository.getIndividualTiers()
        assertEquals(3, tiers.size)

        val modest = tiers.first { it.tierId == IndividualTierId.MODEST }
        assertEquals("0–3 yrs", modest.experienceRange)
        assertEquals(7_500_000L, modest.priceKobo)
        assertEquals("₦75,000", CurrencyFormatter.formatNairaFromKobo(modest.priceKobo))
        assertEquals("~$55", CurrencyFormatter.formatIndicativeUsdFromKobo(modest.priceKobo))
        assertEquals("5–7 business days", modest.turnaroundTime)
        assertTrue(modest.deliverables.containsAll(listOf(
            "30-min call",
            "DISC 4-page brief",
            "2-page CV Diagnostic",
            "Marked-up CV",
            "LinkedIn Quick Polish",
            "1-page Career Alignment Memo"
        )))

        val pro = tiers.first { it.tierId == IndividualTierId.PRO }
        assertEquals("4–8 yrs", pro.experienceRange)
        assertEquals(18_500_000L, pro.priceKobo)
        assertEquals("₦185,000", CurrencyFormatter.formatNairaFromKobo(pro.priceKobo))
        assertEquals("~$137", CurrencyFormatter.formatIndicativeUsdFromKobo(pro.priceKobo))
        assertEquals("7–10 business days", pro.turnaroundTime)
        assertTrue(pro.deliverables.containsAll(listOf(
            "60-min session",
            "DISC + Big Five 12-page report",
            "ATS CV ReVAMP Word/PDF",
            "Full LinkedIn + Banner",
            "5-page Career Alignment Report",
            "3-page Dossier"
        )))

        val premium = tiers.first { it.tierId == IndividualTierId.PREMIUM }
        assertEquals("8+ yrs / 15+ C-suite bespoke", premium.experienceRange)
        assertEquals(42_500_000L, premium.priceKobo)
        assertEquals("₦425,000", CurrencyFormatter.formatNairaFromKobo(premium.priceKobo))
        assertEquals("~$314", CurrencyFormatter.formatIndicativeUsdFromKobo(premium.priceKobo))
        assertEquals("10–14 business days", premium.turnaroundTime)
        assertTrue(premium.deliverables.containsAll(listOf(
            "2-hr session + quarterly advisory",
            "Deep psychometric + 360° report",
            "Executive Narrative CV",
            "Executive LinkedIn + Content Calendar",
            "3–5 yr Visual Career RoadMap",
            "C-Suite Dossier",
            "Business Development Profile Kit"
        )))
    }

    @Test
    fun alaCarteModules_matchAllSixPricesInKobo() {
        val modules = repository.getAlaCarteModules()
        assertEquals(6, modules.size)

        val expectedPrices = mapOf(
            "LinkedIn Evaluation & Optimisation" to 10_500_000L,
            "Dossier Building & Crafting" to 15_500_000L,
            "Career RoadMap Development" to 19_500_000L,
            "Personality & CV Integration" to 13_500_000L,
            "Executive Personality Report" to 11_500_000L,
            "Personal Branding Kit" to 16_500_000L
        )
        expectedPrices.forEach { (name, expectedKobo) ->
            val found = modules.firstOrNull { it.name == name }
            assertNotNull("Missing module $name", found)
            assertEquals("Wrong kobo price for $name", expectedKobo, found!!.priceKobo)
        }
    }

    @Test
    fun organisationalServiceLines_matchAllSevenLinesAndPricing() {
        val lines = repository.getOrganisationalServiceLines()
        assertEquals(7, lines.size)

        val compliance = lines.first { it.name == "Business Registration & Compliance" }
        assertEquals(25_000_000L, compliance.startingPriceKobo)
        assertEquals("from ₦250,000", compliance.priceDisplayLabel)
        assertTrue(compliance.complianceTags.any { it.contains("CAC") })
        assertTrue(compliance.complianceTags.any { it.contains("NRS 2026") })
        assertTrue(compliance.complianceTags.any { it.contains("NSITF") })
        assertTrue(compliance.complianceTags.any { it.contains("PENCOM") })
        assertTrue(compliance.complianceTags.any { it.contains("ITF") })
        assertTrue(compliance.complianceTags.any { it.contains("NDPC") })

        val ld = lines.first { it.name == "Learning & Development" }
        assertEquals(30_000_000L, ld.startingPriceKobo)
        assertEquals(OrganisationalPricingUnit.PER_SESSION, ld.pricingUnit)
        assertEquals("from ₦300,000/session", ld.priceDisplayLabel)

        assertEquals(40_000_000L, lines.first { it.name == "HR Consulting & Policy Design" }.startingPriceKobo)
        assertEquals(45_000_000L, lines.first { it.name == "Talent Strategy & Profiling" }.startingPriceKobo)
        assertEquals(55_000_000L, lines.first { it.name == "Employer Branding & Recruitment" }.startingPriceKobo)

        val exec = lines.first { it.name == "Executive & Leadership Development" }
        assertEquals(75_000_000L, exec.startingPriceKobo)
        assertEquals(OrganisationalPricingUnit.PER_LEADER, exec.pricingUnit)
        assertEquals("from ₦750,000/leader", exec.priceDisplayLabel)

        val advisory = lines.first { it.name == "Strategic Advisory & Partnerships" }
        assertNull(advisory.startingPriceKobo)
        assertEquals(OrganisationalPricingUnit.CUSTOM, advisory.pricingUnit)
        assertEquals("Custom", advisory.priceDisplayLabel)
    }

    @Test
    fun sponsorshipTiers_matchTotalsAndAllocationMath() {
        val tiers = repository.getSponsorshipTiers()
        assertEquals(5, tiers.size)

        val expectedTotals = mapOf(
            "Pathfinder" to 750_000_000L,
            "Catalyst" to 925_000_000L,
            "Architect" to 850_000_000L,
            "Institutional Partner" to 450_000_000L,
            "Founding Regional Partner" to 4_200_000_000L
        )

        tiers.forEach { tier ->
            assertEquals(expectedTotals[tier.name], tier.totalPriceKobo)
            val computed = repository.calculateSponsorTotalKobo(
                modestCount = tier.modestCount,
                proCount = tier.proCount,
                premiumCount = tier.premiumCount,
                workshopCount = tier.workshopCount
            )
            assertEquals("Computed mismatch for ${tier.name}", tier.totalPriceKobo, computed)
        }
    }

    @Test
    fun sponsorWorkedExampleMath_100Modest_50Pro_20Premium_equalsExactNairaAndUsd() {
        val viewModel = SponsorCalculatorViewModel(repository)
        viewModel.setCounts(modest = 100, pro = 50, premium = 20, workshops = 0)

        val state = viewModel.uiState.value
        assertEquals(2_525_000_000L, state.totalKobo)
        assertEquals("₦25,250,000", state.formattedNaira)
        assertEquals(18_648L, state.indicativeUsd)
        assertEquals("~$18,648", state.formattedUsd)
        assertEquals(170, state.directBeneficiaries)
    }

    @Test
    fun sponsorCalculator_presetsCountersAndMouFlowWorkCorrectly() {
        val viewModel = SponsorCalculatorViewModel(repository)

        val founding = ProClarityCatalogSeed.sponsorshipTiers.first { it.name == "Founding Regional Partner" }
        viewModel.applyPreset(founding)
        assertEquals(500, viewModel.uiState.value.modestCount)
        assertEquals(10, viewModel.uiState.value.workshopCount)
        assertEquals(4_200_000_000L, viewModel.uiState.value.totalKobo)
        assertEquals("₦42,000,000", viewModel.uiState.value.formattedNaira)

        // Increment/decrement clamps cleanly at zero
        viewModel.resetCounters()
        assertEquals(0L, viewModel.uiState.value.totalKobo)
        viewModel.incrementModest(-5)
        assertEquals(0, viewModel.uiState.value.modestCount)

        // MOU validation prevents empty submission
        viewModel.incrementPro(5)
        viewModel.openMouFlow()
        viewModel.submitMouRequest()
        assertNotNull(viewModel.uiState.value.mouValidationError)

        // Valid MOU submission creates draft
        viewModel.updateMouOrganisationName("Apex Foundation")
        viewModel.updateMouContactName("Adaeze Okafor")
        viewModel.updateMouContactEmail("adaeze@apexfoundation.org")
        viewModel.submitMouRequest()
        val draft = viewModel.uiState.value.submittedMouDraft
        assertNotNull(draft)
        assertEquals("Apex Foundation", draft!!.organisationName)
        assertEquals(92_500_000L, draft.totalNairaKobo)
    }

    @Test
    fun catalogAndPlaybooks_haveGloballyUniqueKeys() {
        val catalogIds = (
            ProClarityCatalogSeed.individualTiers.map { it.id } +
                ProClarityCatalogSeed.alaCarteModules.map { it.id } +
                ProClarityCatalogSeed.organisationalServiceLines.map { it.id } +
                ProClarityCatalogSeed.sponsorshipTiers.map { it.id }
            )
        assertEquals(catalogIds.size, catalogIds.toSet().size)

        val playbookIds = ProClarityCatalogSeed.sectorPlaybooks.map { it.id }
        assertEquals(playbookIds.size, playbookIds.toSet().size)
    }

    @Test
    fun tierRecommender_mapsExperienceAndGoalsAccurately() {
        val entry = repository.recommend(
            experienceBand = ExperienceBand.EARLY_CAREER,
            primaryGoal = PrimaryGoal.CAREER_LAUNCH,
            needsInternationalPositioning = false
        )
        assertEquals(IndividualTierId.MODEST, entry.recommendedTier?.tierId)

        val exec = repository.recommend(
            experienceBand = ExperienceBand.C_SUITE_BESPOKE,
            primaryGoal = PrimaryGoal.EXECUTIVE_AUTHORITY,
            needsInternationalPositioning = true
        )
        assertEquals(IndividualTierId.PREMIUM, exec.recommendedTier?.tierId)
        assertTrue(exec.recommendedModules.isNotEmpty())
    }
}
