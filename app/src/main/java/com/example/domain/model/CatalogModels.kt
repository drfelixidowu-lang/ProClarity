package com.example.domain.model

import androidx.compose.runtime.Immutable

enum class IndividualTierId {
    MODEST,
    PRO,
    PREMIUM
}

enum class CatalogSection(val label: String) {
    ALL("All Services"),
    INDIVIDUAL("Individual Tiers"),
    ALA_CARTE("À La Carte"),
    ORGANISATIONAL("Organisational"),
    SPONSORSHIP("Sponsorships")
}

enum class OrganisationalPricingUnit {
    FLAT_FROM,
    PER_SESSION,
    PER_LEADER,
    CUSTOM
}

@Immutable
data class IndividualTier(
    val id: String,
    val tierId: IndividualTierId,
    val name: String,
    val experienceRange: String,
    val priceKobo: Long,
    val turnaroundTime: String,
    val tagline: String,
    val consultationSummary: String,
    val deliverables: List<String>,
    val idealFor: String
)

@Immutable
data class AlaCarteModule(
    val id: String,
    val name: String,
    val priceKobo: Long,
    val turnaroundTime: String,
    val summary: String,
    val deliverables: List<String>
)

@Immutable
data class OrganisationalServiceLine(
    val id: String,
    val name: String,
    val startingPriceKobo: Long?,
    val pricingUnit: OrganisationalPricingUnit,
    val priceDisplayLabel: String,
    val summary: String,
    val scopeItems: List<String>,
    val complianceTags: List<String>
)

@Immutable
data class SponsorshipTier(
    val id: String,
    val name: String,
    val badge: String,
    val modestCount: Int,
    val proCount: Int,
    val premiumCount: Int,
    val workshopCount: Int,
    val totalPriceKobo: Long,
    val allocationSummary: String,
    val impactHighlight: String
)

@Immutable
data class SectorPlaybook(
    val id: String,
    val sectorName: String,
    val corridorBadge: String,
    val summary: String,
    val regulatoryAnchors: List<String>,
    val talentChallenges: List<String>,
    val recommendedOrgServiceIds: List<String>,
    val recommendedIndividualTierId: IndividualTierId,
    val recommendedModuleIds: List<String>,
    val ninetyDayRoadmap: List<String>
)

enum class ExperienceBand(val label: String, val yearsLabel: String) {
    EARLY_CAREER("Early Career & Graduates", "0–3 yrs"),
    MID_CAREER("Mid-Career & Managers", "4–8 yrs"),
    SENIOR_LEADER("Senior Leaders & Directors", "8–14 yrs"),
    C_SUITE_BESPOKE("C-Suite, Founders & Board", "15+ yrs bespoke")
}

enum class PrimaryGoal(val label: String, val description: String) {
    CAREER_LAUNCH("CV Clarity & Job Readiness", "Diagnostic audit, DISC clarity, and quick LinkedIn polish"),
    CAREER_ACCELERATION("Mid-Career Transition & ATS", "Full ATS CV revamp, LinkedIn banner, and 5-page alignment"),
    EXECUTIVE_AUTHORITY("Executive & Board Positioning", "360° psychometric depth, C-suite dossier, and 3–5 yr roadmap"),
    TARGETED_UPGRADE("Targeted Specialist Upgrade", "Focus on one high-leverage asset via À La Carte modules"),
    ORG_TRANSFORMATION("Organisational Compliance & HR", "Regulatory alignment, L&D, talent strategy, or global expansion")
}

@Immutable
data class TierRecommendationResult(
    val recommendedTier: IndividualTier?,
    val recommendedModules: List<AlaCarteModule>,
    val recommendedOrgServices: List<OrganisationalServiceLine>,
    val rationale: String,
    val estimatedInvestmentKobo: Long?,
    val turnaroundEstimate: String
)

@Immutable
data class CohortMouDraft(
    val organisationName: String,
    val contactName: String,
    val contactEmail: String,
    val targetRegionOrSector: String,
    val preferredQuarter: String,
    val notes: String,
    val modestCount: Int,
    val proCount: Int,
    val premiumCount: Int,
    val workshopCount: Int,
    val totalNairaKobo: Long,
    val indicativeUsd: Long,
    val matchedPresetName: String?
)
