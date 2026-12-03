package com.example.ui.playbook

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import com.example.data.ProClarityRepository
import com.example.domain.model.AlaCarteModule
import com.example.domain.model.IndividualTier
import com.example.domain.model.OrganisationalServiceLine
import com.example.domain.model.SectorPlaybook
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class PlaybookCorridorFilter(val label: String) {
    ALL("All Sectors"),
    GLOBAL_EXPANSION("UK / US / UAE Corridor"),
    NIGERIA_STATUTORY("NRS 2026 & CAC Focus"),
    LEADERSHIP_PIPELINE("Executive & C-Suite")
}

@Immutable
data class ResolvedPlaybookDetail(
    val playbook: SectorPlaybook,
    val recommendedTier: IndividualTier,
    val recommendedModules: List<AlaCarteModule>,
    val recommendedOrgServices: List<OrganisationalServiceLine>
)

@Immutable
data class SectorPlaybookUiState(
    val searchQuery: String = "",
    val corridorFilter: PlaybookCorridorFilter = PlaybookCorridorFilter.ALL,
    val playbooks: List<SectorPlaybook> = emptyList(),
    val selectedPlaybookDetail: ResolvedPlaybookDetail? = null
)

class SectorPlaybookViewModel(
    private val repository: ProClarityRepository = ProClarityRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(buildState("", PlaybookCorridorFilter.ALL, "sector_fintech"))
    val uiState: StateFlow<SectorPlaybookUiState> = _uiState.asStateFlow()

    fun updateSearchQuery(query: String) {
        _uiState.update { current ->
            buildState(query, current.corridorFilter, current.selectedPlaybookDetail?.playbook?.id)
        }
    }

    fun selectCorridorFilter(filter: PlaybookCorridorFilter) {
        _uiState.update { current ->
            buildState(current.searchQuery, filter, current.selectedPlaybookDetail?.playbook?.id)
        }
    }

    fun selectPlaybook(playbookId: String) {
        _uiState.update { current ->
            buildState(current.searchQuery, current.corridorFilter, playbookId)
        }
    }

    private fun buildState(
        query: String,
        filter: PlaybookCorridorFilter,
        selectedId: String?
    ): SectorPlaybookUiState {
        val q = query.trim().lowercase()
        val filtered = repository.getSectorPlaybooks().filter { pb ->
            val matchesQuery = q.isEmpty() ||
                pb.sectorName.lowercase().contains(q) ||
                pb.corridorBadge.lowercase().contains(q) ||
                pb.summary.lowercase().contains(q) ||
                pb.regulatoryAnchors.any { it.lowercase().contains(q) } ||
                pb.talentChallenges.any { it.lowercase().contains(q) }

            val matchesFilter = when (filter) {
                PlaybookCorridorFilter.ALL -> true
                PlaybookCorridorFilter.GLOBAL_EXPANSION ->
                    pb.corridorBadge.contains("London", ignoreCase = true) ||
                        pb.corridorBadge.contains("Dubai", ignoreCase = true) ||
                        pb.corridorBadge.contains("UK/US", ignoreCase = true) ||
                        pb.corridorBadge.contains("Diaspora", ignoreCase = true)
                PlaybookCorridorFilter.NIGERIA_STATUTORY ->
                    pb.regulatoryAnchors.any { it.contains("NRS 2026", ignoreCase = true) || it.contains("CAC", ignoreCase = true) }
                PlaybookCorridorFilter.LEADERSHIP_PIPELINE ->
                    pb.recommendedOrgServiceIds.contains("org_exec_leadership") ||
                        pb.recommendedIndividualTierId.name == "PREMIUM"
            }
            matchesQuery && matchesFilter
        }

        val activePlaybook = filtered.firstOrNull { it.id == selectedId } ?: filtered.firstOrNull()
        val detail = activePlaybook?.let { pb ->
            ResolvedPlaybookDetail(
                playbook = pb,
                recommendedTier = repository.getIndividualTierById(pb.recommendedIndividualTierId),
                recommendedModules = repository.getModulesByIds(pb.recommendedModuleIds),
                recommendedOrgServices = repository.getOrgServicesByIds(pb.recommendedOrgServiceIds)
            )
        }

        return SectorPlaybookUiState(
            searchQuery = query,
            corridorFilter = filter,
            playbooks = filtered,
            selectedPlaybookDetail = detail
        )
    }
}
