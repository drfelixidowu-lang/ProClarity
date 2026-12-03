package com.example.domain.model

import androidx.compose.runtime.Immutable

enum class CopilotServiceTrack(val label: String) {
    MODEST("MODEST (0–3 yrs)"),
    PRO("PRO (4–8 yrs)"),
    PREMIUM("PREMIUM (8+ / C-Suite)"),
    ORGANISATIONAL("ORGANISATIONAL")
}

@Immutable
data class PromptTemplateSpec(
    val id: String,
    val track: CopilotServiceTrack,
    val title: String,
    val scopeSummary: String,
    val outputFormat: String,
    val requiresLicensedLegalOrTaxSignOff: Boolean = false,
    val linkedDeliverableId: String? = null,
    val targetDeliverableCategory: DeliverableType = DeliverableType.PDF_REPORT
)

@Immutable
data class PiiRedactionConfig(
    val redactFullName: Boolean = true,
    val redactContactDetails: Boolean = true,
    val redactCurrentEmployer: Boolean = false,
    val redactStatutoryIds: Boolean = true
)

@Immutable
data class ClientContextForPrompt(
    val clientAlias: String,
    val realFullName: String,
    val email: String,
    val phone: String,
    val currentEmployer: String,
    val statutoryReference: String,
    val targetMarkets: List<String>,
    val targetRoles: List<String>,
    val psychometricSummary: String,
    val cvHighlights: String,
    val sectorComplianceScope: String = ""
)

@Immutable
data class AssembledPromptPayload(
    val template: PromptTemplateSpec,
    val systemPrompt: String,
    val userPayload: String,
    val redactionAuditTags: List<String>,
    val requiresStatutoryDisclaimer: Boolean
)

@Immutable
data class DemographicSlice(
    val label: String,
    val count: Int,
    val percentage: Float
)

@Immutable
data class LocationSlice(
    val regionLabel: String,
    val countryCode: String,
    val count: Int,
    val percentage: Float
)

@Immutable
data class PlacementIndicatorSlice(
    val outcomeLabel: String,
    val count: Int,
    val percentage: Float
)

@Immutable
data class SponsorCohortSummary(
    val cohortId: String,
    val cohortName: String,
    val sponsorOrganisation: String,
    val tierMixSummary: String,
    val totalEnrolled: Int,
    val onboardedCount: Int,
    val inProgressCount: Int,
    val completedCount: Int,
    val averageCompletionPercent: Float,
    val genderBreakdown: List<DemographicSlice>,
    val locationBreakdown: List<LocationSlice>,
    val csatAverage: Double,
    val npsScore: Int,
    val surveyResponseCount: Int,
    val ninetyDayConversionPercent: Double,
    val sixMonthPlacementPercent: Double,
    val sixMonthRetentionPercent: Double,
    val placementIndicators: List<PlacementIndicatorSlice>,
    val ndpaComplianceStatement: String
)
