package com.example.ui.copilot

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PractitionerCopilotRepository
import com.example.data.local.PractitionerQueueEntity
import com.example.domain.copilot.PromptTemplateRegistry
import com.example.domain.model.AssembledPromptPayload
import com.example.domain.model.CopilotServiceTrack
import com.example.domain.model.PiiRedactionConfig
import com.example.domain.model.PromptTemplateSpec
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class PractitionerQueueUiState(
    val selectedTrackFilter: CopilotServiceTrack? = null,
    val allQueueItems: List<PractitionerQueueEntity> = emptyList(),
    val visibleQueueItems: List<PractitionerQueueEntity> = emptyList(),
    val selectedQueueId: String? = null,
    val selectedTemplateId: String = "pro_linkedin_banner_brief",
    val redactionConfig: PiiRedactionConfig = PiiRedactionConfig(),
    val assembledPrompt: AssembledPromptPayload? = null,
    val draftEditorText: String = "",
    val practitionerSignerName: String = "Amaka Eze (Senior Career Strategist)",
    val pendingCount: Int = 0,
    val signedOffCount: Int = 0,
    val statusMessage: String? = null,
    val errorMessage: String? = null
) {
    val selectedItem: PractitionerQueueEntity?
        get() = visibleQueueItems.firstOrNull { it.id == selectedQueueId }
            ?: allQueueItems.firstOrNull { it.id == selectedQueueId }

    val availableTemplatesForSelected: List<PromptTemplateSpec>
        get() {
            val track = selectedItem?.track ?: CopilotServiceTrack.PRO
            return PromptTemplateRegistry.templatesForTrack(track)
        }
}

class PractitionerQueueViewModel(
    private val copilotRepository: PractitionerCopilotRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PractitionerQueueUiState())
    val uiState: StateFlow<PractitionerQueueUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            copilotRepository.ensureQueueSeeded()
        }
        viewModelScope.launch {
            copilotRepository.queueSortedBySlaFlow.collectLatest { items ->
                _uiState.update { current ->
                    val filtered = current.selectedTrackFilter?.let { filter ->
                        items.filter { it.track == filter }
                    } ?: items
                    val currentSelected = filtered.firstOrNull { it.id == current.selectedQueueId }
                        ?: filtered.firstOrNull()
                    val shouldHydrateSelected =
                        current.selectedQueueId == null || current.selectedQueueId != currentSelected?.id

                    current.copy(
                        allQueueItems = items,
                        visibleQueueItems = filtered,
                        selectedQueueId = currentSelected?.id,
                        selectedTemplateId = if (shouldHydrateSelected && currentSelected != null) {
                            currentSelected.selectedTemplateId
                        } else {
                            current.selectedTemplateId
                        },
                        draftEditorText = if (shouldHydrateSelected && currentSelected != null) {
                            currentSelected.draftContent
                        } else {
                            current.draftEditorText
                        },
                        pendingCount = items.count { it.qaApprovedBy.isNullOrBlank() },
                        signedOffCount = items.count { !it.qaApprovedBy.isNullOrBlank() }
                    )
                }
            }
        }
    }

    fun selectTrackFilter(track: CopilotServiceTrack?) {
        _uiState.update { current ->
            val filtered = track?.let { t ->
                current.allQueueItems.filter { it.track == t }
            } ?: current.allQueueItems
            val nextSelected = filtered.firstOrNull { it.id == current.selectedQueueId }
                ?: filtered.firstOrNull()
            val changedSelection = nextSelected?.id != current.selectedQueueId
            current.copy(
                selectedTrackFilter = track,
                visibleQueueItems = filtered,
                selectedQueueId = nextSelected?.id,
                selectedTemplateId = if (changedSelection && nextSelected != null) {
                    nextSelected.selectedTemplateId
                } else {
                    current.selectedTemplateId
                },
                draftEditorText = if (changedSelection && nextSelected != null) {
                    nextSelected.draftContent
                } else {
                    current.draftEditorText
                },
                assembledPrompt = if (changedSelection) null else current.assembledPrompt
            )
        }
    }

    fun selectQueueItem(queueId: String) {
        val target = _uiState.value.allQueueItems.firstOrNull { it.id == queueId } ?: return
        _uiState.update {
            it.copy(
                selectedQueueId = target.id,
                selectedTemplateId = target.selectedTemplateId,
                draftEditorText = target.draftContent,
                assembledPrompt = null,
                statusMessage = null,
                errorMessage = null
            )
        }
    }

    fun selectTemplate(templateId: String) {
        _uiState.update {
            it.copy(selectedTemplateId = templateId, assembledPrompt = null, errorMessage = null)
        }
    }

    fun toggleRedactFullName(enabled: Boolean) {
        _uiState.update {
            it.copy(
                redactionConfig = it.redactionConfig.copy(redactFullName = enabled),
                assembledPrompt = null
            )
        }
    }

    fun toggleRedactContactDetails(enabled: Boolean) {
        _uiState.update {
            it.copy(
                redactionConfig = it.redactionConfig.copy(redactContactDetails = enabled),
                assembledPrompt = null
            )
        }
    }

    fun toggleRedactEmployer(enabled: Boolean) {
        _uiState.update {
            it.copy(
                redactionConfig = it.redactionConfig.copy(redactCurrentEmployer = enabled),
                assembledPrompt = null
            )
        }
    }

    fun toggleRedactStatutoryIds(enabled: Boolean) {
        _uiState.update {
            it.copy(
                redactionConfig = it.redactionConfig.copy(redactStatutoryIds = enabled),
                assembledPrompt = null
            )
        }
    }

    fun assembleOneTapPrompt() {
        val current = _uiState.value
        val item = current.selectedItem ?: return
        val templateId = current.availableTemplatesForSelected
            .firstOrNull { it.id == current.selectedTemplateId }?.id
            ?: current.availableTemplatesForSelected.firstOrNull()?.id
            ?: return

        viewModelScope.launch {
            val result = copilotRepository.assemblePromptPayload(
                queueId = item.id,
                templateId = templateId,
                redactionConfig = current.redactionConfig
            )
            result.onSuccess { payload ->
                _uiState.update {
                    it.copy(
                        selectedTemplateId = payload.template.id,
                        assembledPrompt = payload,
                        statusMessage = "Assembled zero-hallucination prompt for ${payload.template.title}.",
                        errorMessage = null
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(errorMessage = err.message ?: "Unable to assemble prompt payload.")
                }
            }
        }
    }

    fun updateDraftText(text: String) {
        _uiState.update { it.copy(draftEditorText = text, errorMessage = null) }
    }

    fun saveDraftEdit() {
        val current = _uiState.value
        val item = current.selectedItem ?: return
        viewModelScope.launch {
            copilotRepository.saveDraftEdit(item.id, current.draftEditorText)
            _uiState.update {
                it.copy(
                    statusMessage = "Draft changes saved locally for ${item.clientAlias}.",
                    errorMessage = null
                )
            }
        }
    }

    fun updatePractitionerSigner(name: String) {
        _uiState.update { it.copy(practitionerSignerName = name, errorMessage = null) }
    }

    fun signOffAndReleaseToVault() {
        val current = _uiState.value
        val item = current.selectedItem ?: return
        _uiState.update {
            it.copy(
                statusMessage = "Submitting QA sign-off for ${item.clientAlias}...",
                errorMessage = null
            )
        }
        viewModelScope.launch {
            val result = copilotRepository.signOffAndReleaseToClientVault(
                queueId = item.id,
                practitionerName = current.practitionerSignerName,
                finalDraftContent = current.draftEditorText
            )
            result.onSuccess { released ->
                _uiState.update {
                    it.copy(
                        statusMessage = "QA Signed by ${released.qaApprovedBy} (epoch ${released.qaApprovedEpoch}) & released to Client Vault.",
                        errorMessage = null
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        errorMessage = err.message ?: "Unable to sign off deliverable.",
                        statusMessage = null
                    )
                }
            }
        }
    }
}
