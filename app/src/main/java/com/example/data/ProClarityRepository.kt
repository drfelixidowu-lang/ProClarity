package com.example.data

import com.example.domain.model.AlaCarteModule
import com.example.domain.model.ExperienceBand
import com.example.domain.model.IndividualTier
import com.example.domain.model.IndividualTierId
import com.example.domain.model.OrganisationalServiceLine
import com.example.domain.model.PrimaryGoal
import com.example.domain.model.SectorPlaybook
import com.example.domain.model.SponsorshipTier
import com.example.domain.model.TierRecommendationResult

class ProClarityRepository {

    fun getIndividualTiers(): List<IndividualTier> = ProClarityCatalogSeed.individualTiers

    fun getAlaCarteModules(): List<AlaCarteModule> = ProClarityCatalogSeed.alaCarteModules

    fun getOrganisationalServiceLines(): List<OrganisationalServiceLine> =
        ProClarityCatalogSeed.organisationalServiceLines

    fun getSponsorshipTiers(): List<SponsorshipTier> = ProClarityCatalogSeed.sponsorshipTiers

    fun getSectorPlaybooks(): List<SectorPlaybook> = ProClarityCatalogSeed.sectorPlaybooks

    fun getIndividualTierById(tierId: IndividualTierId): IndividualTier =
        ProClarityCatalogSeed.individualTiers.first { it.tierId == tierId }

    fun getModulesByIds(ids: List<String>): List<AlaCarteModule> =
        ProClarityCatalogSeed.alaCarteModules.filter { it.id in ids }

    fun getOrgServicesByIds(ids: List<String>): List<OrganisationalServiceLine> =
        ProClarityCatalogSeed.organisationalServiceLines.filter { it.id in ids }

    fun calculateSponsorTotalKobo(
        modestCount: Int,
        proCount: Int,
        premiumCount: Int,
        workshopCount: Int
    ): Long {
        val m = modestCount.coerceAtLeast(0).toLong()
        val p = proCount.coerceAtLeast(0).toLong()
        val pr = premiumCount.coerceAtLeast(0).toLong()
        val w = workshopCount.coerceAtLeast(0).toLong()
        return (m * ProClarityCatalogSeed.MODEST_UNIT_KOBO) +
            (p * ProClarityCatalogSeed.PRO_UNIT_KOBO) +
            (pr * ProClarityCatalogSeed.PREMIUM_UNIT_KOBO) +
            (w * ProClarityCatalogSeed.WORKSHOP_UNIT_KOBO)
    }

    fun recommend(
        experienceBand: ExperienceBand,
        primaryGoal: PrimaryGoal,
        needsInternationalPositioning: Boolean
    ): TierRecommendationResult {
        val tiers = getIndividualTiers()
        val modules = getAlaCarteModules()
        val orgServices = getOrganisationalServiceLines()

        if (primaryGoal == PrimaryGoal.ORG_TRANSFORMATION) {
            val selectedOrg = if (needsInternationalPositioning) {
                orgServices.filter {
                    it.id in listOf("org_compliance", "org_strategic_advisory", "org_exec_leadership")
                }
            } else {
                orgServices.filter {
                    it.id in listOf("org_compliance", "org_hr_consulting", "org_ld")
                }
            }
            val execTier = if (experienceBand == ExperienceBand.C_SUITE_BESPOKE || experienceBand == ExperienceBand.SENIOR_LEADER) {
                tiers.first { it.tierId == IndividualTierId.PREMIUM }
            } else null
            return TierRecommendationResult(
                recommendedTier = execTier,
                recommendedModules = emptyList(),
                recommendedOrgServices = selectedOrg,
                rationale = "Your priority centres on enterprise readiness—combining CAC & NRS 2026 compliance, structured HR governance, and leadership capability.",
                estimatedInvestmentKobo = selectedOrg.mapNotNull { it.startingPriceKobo }.sumOf { it },
                turnaroundEstimate = "2–6 weeks engagement scope"
            )
        }

        if (primaryGoal == PrimaryGoal.TARGETED_UPGRADE) {
            val selectedModules = when (experienceBand) {
                ExperienceBand.EARLY_CAREER -> modules.filter { it.id in listOf("mod_linkedin", "mod_personality_cv") }
                ExperienceBand.MID_CAREER -> modules.filter { it.id in listOf("mod_dossier", "mod_linkedin") }
                ExperienceBand.SENIOR_LEADER -> modules.filter { it.id in listOf("mod_roadmap", "mod_exec_personality") }
                ExperienceBand.C_SUITE_BESPOKE -> modules.filter { it.id in listOf("mod_dossier", "mod_branding_kit") }
            }
            val totalKobo = selectedModules.sumOf { it.priceKobo }
            return TierRecommendationResult(
                recommendedTier = null,
                recommendedModules = selectedModules,
                recommendedOrgServices = emptyList(),
                rationale = "Instead of a full package, these targeted À La Carte modules directly solve your highest-leverage positioning gap.",
                estimatedInvestmentKobo = totalKobo,
                turnaroundEstimate = "5–8 business days"
            )
        }

        val tierId = when {
            primaryGoal == PrimaryGoal.EXECUTIVE_AUTHORITY -> IndividualTierId.PREMIUM
            experienceBand == ExperienceBand.C_SUITE_BESPOKE || experienceBand == ExperienceBand.SENIOR_LEADER -> IndividualTierId.PREMIUM
            primaryGoal == PrimaryGoal.CAREER_ACCELERATION || experienceBand == ExperienceBand.MID_CAREER -> IndividualTierId.PRO
            else -> IndividualTierId.MODEST
        }

        val chosenTier = tiers.first { it.tierId == tierId }
        val complementaryModules = when {
            needsInternationalPositioning && tierId != IndividualTierId.PREMIUM ->
                modules.filter { it.id in listOf("mod_dossier", "mod_branding_kit") }
            needsInternationalPositioning && tierId == IndividualTierId.PREMIUM ->
                modules.filter { it.id == "mod_roadmap" }
            else -> emptyList()
        }

        val rationale = buildString {
            append("Matched to ${chosenTier.name} (${chosenTier.experienceRange}) for ${primaryGoal.label.lowercase()}.")
            if (needsInternationalPositioning) {
                append(" Includes global corridor positioning guidance for UK/US/UAE or multinational applications.")
            }
        }

        return TierRecommendationResult(
            recommendedTier = chosenTier,
            recommendedModules = complementaryModules,
            recommendedOrgServices = emptyList(),
            rationale = rationale,
            estimatedInvestmentKobo = chosenTier.priceKobo,
            turnaroundEstimate = chosenTier.turnaroundTime
        )
    }
}
