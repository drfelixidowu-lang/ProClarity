package com.example.ui.catalog

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import com.example.data.ProClarityRepository
import com.example.domain.model.AlaCarteModule
import com.example.domain.model.CatalogSection
import com.example.domain.model.IndividualTier
import com.example.domain.model.OrganisationalServiceLine
import com.example.domain.model.SponsorshipTier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@Immutable
data class ServiceCatalogUiState(
    val selectedSection: CatalogSection = CatalogSection.ALL,
    val searchQuery: String = "",
    val expandedItemId: String? = "tier_pro",
    val individualTiers: List<IndividualTier> = emptyList(),
    val alaCarteModules: List<AlaCarteModule> = emptyList(),
    val organisationalServices: List<OrganisationalServiceLine> = emptyList(),
    val sponsorshipTiers: List<SponsorshipTier> = emptyList()
) {
    val hasResults: Boolean
        get() = individualTiers.isNotEmpty() ||
            alaCarteModules.isNotEmpty() ||
            organisationalServices.isNotEmpty() ||
            sponsorshipTiers.isNotEmpty()
}

class ServiceCatalogViewModel(
    private val repository: ProClarityRepository = ProClarityRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(buildState(CatalogSection.ALL, "", "tier_pro"))
    val uiState: StateFlow<ServiceCatalogUiState> = _uiState.asStateFlow()

    fun selectSection(section: CatalogSection) {
        _uiState.update { current ->
            buildState(section, current.searchQuery, current.expandedItemId)
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { current ->
            buildState(current.selectedSection, query, current.expandedItemId)
        }
    }

    fun toggleExpandedItem(id: String) {
        _uiState.update { current ->
            current.copy(expandedItemId = if (current.expandedItemId == id) null else id)
        }
    }

    private fun buildState(
        section: CatalogSection,
        query: String,
        expandedItemId: String?
    ): ServiceCatalogUiState {
        val q = query.trim().lowercase()

        val individuals = if (section == CatalogSection.ALL || section == CatalogSection.INDIVIDUAL) {
            repository.getIndividualTiers().filter { tier ->
                q.isEmpty() ||
                    tier.name.lowercase().contains(q) ||
                    tier.experienceRange.lowercase().contains(q) ||
                    tier.tagline.lowercase().contains(q) ||
                    tier.deliverables.any { it.lowercase().contains(q) }
            }
        } else emptyList()

        val modules = if (section == CatalogSection.ALL || section == CatalogSection.ALA_CARTE) {
            repository.getAlaCarteModules().filter { mod ->
                q.isEmpty() ||
                    mod.name.lowercase().contains(q) ||
                    mod.summary.lowercase().contains(q) ||
                    mod.deliverables.any { it.lowercase().contains(q) }
            }
        } else emptyList()

        val orgLines = if (section == CatalogSection.ALL || section == CatalogSection.ORGANISATIONAL) {
            repository.getOrganisationalServiceLines().filter { line ->
                q.isEmpty() ||
                    line.name.lowercase().contains(q) ||
                    line.summary.lowercase().contains(q) ||
                    line.complianceTags.any { it.lowercase().contains(q) } ||
                    line.scopeItems.any { it.lowercase().contains(q) }
            }
        } else emptyList()

        val sponsors = if (section == CatalogSection.ALL || section == CatalogSection.SPONSORSHIP) {
            repository.getSponsorshipTiers().filter { sp ->
                q.isEmpty() ||
                    sp.name.lowercase().contains(q) ||
                    sp.allocationSummary.lowercase().contains(q) ||
                    sp.impactHighlight.lowercase().contains(q)
            }
        } else emptyList()

        return ServiceCatalogUiState(
            selectedSection = section,
            searchQuery = query,
            expandedItemId = expandedItemId,
            individualTiers = individuals,
            alaCarteModules = modules,
            organisationalServices = orgLines,
            sponsorshipTiers = sponsors
        )
    }
}
