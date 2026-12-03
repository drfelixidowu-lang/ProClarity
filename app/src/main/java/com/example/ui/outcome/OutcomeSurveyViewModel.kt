package com.example.ui.outcome

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LifecycleVaultRepository
import com.example.data.OfflineOnboardingRepository
import com.example.data.local.OutcomeSurveyEntity
import com.example.domain.model.EmploymentOutcomeStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class OutcomeSurveyUiState(
    val day10CsatScore: Int = 5,
    val day10NpsScore: Int = 9,
    val ninetyDayConversionPercent: Int = 40,
    val sixMonthStatus: EmploymentOutcomeStatus = EmploymentOutcomeStatus.EMPLOYED_NEW_ROLE,
    val consentGranted: Boolean = false,
    val commentary: String = "",
    val validationError: String? = null,
    val submittedSurvey: OutcomeSurveyEntity? = null,
    val pendingSyncCount: Int = 0
) {
    val npsCategoryLabel: String
        get() = when {
            day10NpsScore >= 9 -> "Promoter ($day10NpsScore/10)"
            day10NpsScore >= 7 -> "Passive ($day10NpsScore/10)"
            else -> "Detractor ($day10NpsScore/10)"
        }
}

class OutcomeSurveyViewModel(
    private val vaultRepository: LifecycleVaultRepository,
    private val onboardingRepository: OfflineOnboardingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OutcomeSurveyUiState())
    val uiState: StateFlow<OutcomeSurveyUiState> = _uiState.asStateFlow()

    private var hasHydrated = false

    init {
        viewModelScope.launch {
            combine(
                vaultRepository.latestSurveyFlow,
                onboardingRepository.pendingOutboxCountFlow
            ) { survey, pendingCount ->
                survey to pendingCount
            }.collectLatest { (survey, pendingCount) ->
                _uiState.update { current ->
                    if (survey != null && !hasHydrateCheck()) {
                        hasHydrated = true
                        current.copy(
                            day10CsatScore = survey.day10CsatScore,
                            day10NpsScore = survey.day10NpsScore,
                            ninetyDayConversionPercent = survey.ninetyDayInterviewConversionPercent,
                            sixMonthStatus = survey.sixMonthStatus,
                            consentGranted = survey.consentGranted,
                            commentary = survey.commentary,
                            submittedSurvey = survey,
                            pendingSyncCount = pendingCount
                        )
                    } else {
                        current.copy(
                            submittedSurvey = survey,
                            pendingSyncCount = pendingCount
                        )
                    }
                }
            }
        }
    }

    private fun hasHydrateCheck(): Boolean = hasHydrated

    fun selectCsat(score: Int) {
        _uiState.update { it.copy(day10CsatScore = score.coerceIn(1, 5), validationError = null) }
    }

    fun selectNps(score: Int) {
        _uiState.update { it.copy(day10NpsScore = score.coerceIn(0, 10), validationError = null) }
    }

    fun updateNinetyDayConversion(percent: Int) {
        _uiState.update {
            it.copy(ninetyDayConversionPercent = percent.coerceIn(0, 100), validationError = null)
        }
    }

    fun selectSixMonthStatus(status: EmploymentOutcomeStatus) {
        _uiState.update { it.copy(sixMonthStatus = status, validationError = null) }
    }

    fun setConsentGranted(granted: Boolean) {
        _uiState.update { it.copy(consentGranted = granted, validationError = null) }
    }

    fun updateCommentary(text: String) {
        _uiState.update { it.copy(commentary = text) }
    }

    fun submitSurvey() {
        val current = _uiState.value
        viewModelScope.launch {
            val result = vaultRepository.submitOutcomeSurvey(
                day10CsatScore = current.day10CsatScore,
                day10NpsScore = current.day10NpsScore,
                ninetyDayInterviewConversionPercent = current.ninetyDayConversionPercent,
                sixMonthStatus = current.sixMonthStatus,
                consentGranted = current.consentGranted,
                commentary = current.commentary
            )
            result.onSuccess { saved ->
                hasHydrated = true
                _uiState.update {
                    it.copy(
                        submittedSurvey = saved,
                        validationError = null
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(validationError = err.message ?: "Consent is required.")
                }
            }
        }
    }
}
