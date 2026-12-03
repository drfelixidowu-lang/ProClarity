package com.example.ui.sponsor

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SponsorDashboardRepository
import com.example.domain.model.SponsorCohortSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class SponsorDashboardUiState(
    val cohorts: List<SponsorCohortSummary> = emptyList(),
    val selectedCohortId: String? = null
) {
    val activeCohort: SponsorCohortSummary?
        get() = cohorts.firstOrNull { it.cohortId == selectedCohortId } ?: cohorts.firstOrNull()
}

class SponsorDashboardViewModel(
    private val dashboardRepository: SponsorDashboardRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SponsorDashboardUiState())
    val uiState: StateFlow<SponsorDashboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            dashboardRepository.ensureCohortsSeeded()
        }
        viewModelScope.launch {
            dashboardRepository.cohortSummariesFlow.collectLatest { summaries ->
                _uiState.update { current ->
                    val validSelection = summaries.firstOrNull { it.cohortId == current.selectedCohortId }?.cohortId
                        ?: summaries.firstOrNull()?.cohortId
                    current.copy(
                        cohorts = summaries,
                        selectedCohortId = validSelection
                    )
                }
            }
        }
    }

    fun selectCohort(cohortId: String) {
        _uiState.update { it.copy(selectedCohortId = cohortId) }
    }
}
