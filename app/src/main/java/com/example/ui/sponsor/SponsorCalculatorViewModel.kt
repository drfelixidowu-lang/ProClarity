package com.example.ui.sponsor

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import com.example.data.ProClarityCatalogSeed
import com.example.data.ProClarityRepository
import com.example.domain.model.CohortMouDraft
import com.example.domain.model.CurrencyFormatter
import com.example.domain.model.SponsorshipTier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@Immutable
data class SponsorCalculatorUiState(
    val modestCount: Int = 100,
    val proCount: Int = 0,
    val premiumCount: Int = 0,
    val workshopCount: Int = 0,
    val totalKobo: Long = ProClarityCatalogSeed.MODEST_UNIT_KOBO * 100L,
    val formattedNaira: String = CurrencyFormatter.formatNairaFromKobo(ProClarityCatalogSeed.MODEST_UNIT_KOBO * 100L),
    val indicativeUsd: Long = CurrencyFormatter.koboToUsdRounded(ProClarityCatalogSeed.MODEST_UNIT_KOBO * 100L),
    val formattedUsd: String = CurrencyFormatter.formatIndicativeUsdFromKobo(ProClarityCatalogSeed.MODEST_UNIT_KOBO * 100L),
    val directBeneficiaries: Int = 100,
    val activePresetId: String? = "sponsor_pathfinder",
    val sponsorshipTiers: List<SponsorshipTier> = ProClarityCatalogSeed.sponsorshipTiers,
    val isMouSheetOpen: Boolean = false,
    val mouOrganisationName: String = "",
    val mouContactName: String = "",
    val mouContactEmail: String = "",
    val mouTargetSector: String = "Youth & Early-Career Employability",
    val mouPreferredQuarter: String = "Q1 2027",
    val mouNotes: String = "",
    val mouValidationError: String? = null,
    val submittedMouDraft: CohortMouDraft? = null
) {
    val modestSubtotalKobo: Long get() = modestCount.toLong() * ProClarityCatalogSeed.MODEST_UNIT_KOBO
    val proSubtotalKobo: Long get() = proCount.toLong() * ProClarityCatalogSeed.PRO_UNIT_KOBO
    val premiumSubtotalKobo: Long get() = premiumCount.toLong() * ProClarityCatalogSeed.PREMIUM_UNIT_KOBO
    val workshopSubtotalKobo: Long get() = workshopCount.toLong() * ProClarityCatalogSeed.WORKSHOP_UNIT_KOBO
}

class SponsorCalculatorViewModel(
    private val repository: ProClarityRepository = ProClarityRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(recalculate(100, 0, 0, 0, SponsorCalculatorUiState()))
    val uiState: StateFlow<SponsorCalculatorUiState> = _uiState.asStateFlow()

    fun applyPreset(tier: SponsorshipTier) {
        _uiState.update { current ->
            recalculate(
                modest = tier.modestCount,
                pro = tier.proCount,
                premium = tier.premiumCount,
                workshops = tier.workshopCount,
                base = current
            )
        }
    }

    fun setCounts(modest: Int, pro: Int, premium: Int, workshops: Int) {
        _uiState.update { current ->
            recalculate(
                modest = modest.coerceIn(0, 10_000),
                pro = pro.coerceIn(0, 10_000),
                premium = premium.coerceIn(0, 10_000),
                workshops = workshops.coerceIn(0, 1_000),
                base = current
            )
        }
    }

    fun incrementModest(delta: Int) {
        _uiState.update { current ->
            recalculate(
                modest = (current.modestCount + delta).coerceIn(0, 10_000),
                pro = current.proCount,
                premium = current.premiumCount,
                workshops = current.workshopCount,
                base = current
            )
        }
    }

    fun incrementPro(delta: Int) {
        _uiState.update { current ->
            recalculate(
                modest = current.modestCount,
                pro = (current.proCount + delta).coerceIn(0, 10_000),
                premium = current.premiumCount,
                workshops = current.workshopCount,
                base = current
            )
        }
    }

    fun incrementPremium(delta: Int) {
        _uiState.update { current ->
            recalculate(
                modest = current.modestCount,
                pro = current.proCount,
                premium = (current.premiumCount + delta).coerceIn(0, 10_000),
                workshops = current.workshopCount,
                base = current
            )
        }
    }

    fun incrementWorkshops(delta: Int) {
        _uiState.update { current ->
            recalculate(
                modest = current.modestCount,
                pro = current.proCount,
                premium = current.premiumCount,
                workshops = (current.workshopCount + delta).coerceIn(0, 1_000),
                base = current
            )
        }
    }

    fun resetCounters() {
        _uiState.update { current ->
            recalculate(0, 0, 0, 0, current)
        }
    }

    fun openMouFlow() {
        _uiState.update { it.copy(isMouSheetOpen = true, mouValidationError = null) }
    }

    fun dismissMouFlow() {
        _uiState.update { it.copy(isMouSheetOpen = false, mouValidationError = null) }
    }

    fun updateMouOrganisationName(value: String) {
        _uiState.update { it.copy(mouOrganisationName = value, mouValidationError = null) }
    }

    fun updateMouContactName(value: String) {
        _uiState.update { it.copy(mouContactName = value, mouValidationError = null) }
    }

    fun updateMouContactEmail(value: String) {
        _uiState.update { it.copy(mouContactEmail = value, mouValidationError = null) }
    }

    fun updateMouTargetSector(value: String) {
        _uiState.update { it.copy(mouTargetSector = value, mouValidationError = null) }
    }

    fun updateMouPreferredQuarter(value: String) {
        _uiState.update { it.copy(mouPreferredQuarter = value, mouValidationError = null) }
    }

    fun updateMouNotes(value: String) {
        _uiState.update { it.copy(mouNotes = value, mouValidationError = null) }
    }

    fun submitMouRequest() {
        _uiState.update { current ->
            if (current.totalKobo <= 0L) {
                return@update current.copy(
                    mouValidationError = "Select at least 1 tier seat or workshop before requesting a Cohort MOU."
                )
            }
            val org = current.mouOrganisationName.trim()
            val contact = current.mouContactName.trim()
            val email = current.mouContactEmail.trim()

            if (org.isEmpty()) {
                return@update current.copy(mouValidationError = "Organisation or sponsor name is required.")
            }
            if (contact.isEmpty()) {
                return@update current.copy(mouValidationError = "Primary contact person is required.")
            }
            if (email.isEmpty() || !email.contains("@") || !email.contains(".")) {
                return@update current.copy(mouValidationError = "Enter a valid official contact email address.")
            }

            val matchedPresetName = current.sponsorshipTiers
                .firstOrNull { it.id == current.activePresetId }
                ?.name

            val draft = CohortMouDraft(
                organisationName = org,
                contactName = contact,
                contactEmail = email,
                targetRegionOrSector = current.mouTargetSector.trim().ifEmpty { "Cross-Sector Cohort" },
                preferredQuarter = current.mouPreferredQuarter.trim().ifEmpty { "Next Available Quarter" },
                notes = current.mouNotes.trim(),
                modestCount = current.modestCount,
                proCount = current.proCount,
                premiumCount = current.premiumCount,
                workshopCount = current.workshopCount,
                totalNairaKobo = current.totalKobo,
                indicativeUsd = current.indicativeUsd,
                matchedPresetName = matchedPresetName
            )

            current.copy(
                isMouSheetOpen = false,
                mouValidationError = null,
                submittedMouDraft = draft
            )
        }
    }

    fun dismissSubmittedMouDraft() {
        _uiState.update { it.copy(submittedMouDraft = null) }
    }

    private fun recalculate(
        modest: Int,
        pro: Int,
        premium: Int,
        workshops: Int,
        base: SponsorCalculatorUiState
    ): SponsorCalculatorUiState {
        val totalKobo = repository.calculateSponsorTotalKobo(modest, pro, premium, workshops)
        val matchedPreset = base.sponsorshipTiers.firstOrNull {
            it.modestCount == modest &&
                it.proCount == pro &&
                it.premiumCount == premium &&
                it.workshopCount == workshops
        }
        return base.copy(
            modestCount = modest,
            proCount = pro,
            premiumCount = premium,
            workshopCount = workshops,
            totalKobo = totalKobo,
            formattedNaira = CurrencyFormatter.formatNairaFromKobo(totalKobo),
            indicativeUsd = CurrencyFormatter.koboToUsdRounded(totalKobo),
            formattedUsd = CurrencyFormatter.formatIndicativeUsdFromKobo(totalKobo),
            directBeneficiaries = modest + pro + premium,
            activePresetId = matchedPreset?.id
        )
    }
}
