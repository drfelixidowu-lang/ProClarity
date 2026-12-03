package com.example.ui.vault

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LifecycleVaultRepository
import com.example.data.local.DeliverableEntity
import com.example.domain.model.DeliverableType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

@Immutable
data class DeliverableVaultUiState(
    val selectedCategory: DeliverableType? = null,
    val allDeliverables: List<DeliverableEntity> = emptyList(),
    val filteredDeliverables: List<DeliverableEntity> = emptyList(),
    val approvedCount: Int = 0,
    val lockedCount: Int = 0,
    val offlineReadyCount: Int = 0,
    val activeViewerDeliverable: DeliverableEntity? = null,
    val activeViewerContent: String? = null,
    val errorMessage: String? = null,
    val statusMessage: String? = null
)

class DeliverableVaultViewModel(
    private val vaultRepository: LifecycleVaultRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DeliverableVaultUiState())
    val uiState: StateFlow<DeliverableVaultUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            vaultRepository.ensureDeliverablesSeeded()
        }
        viewModelScope.launch {
            vaultRepository.deliverablesFlow.collectLatest { items ->
                _uiState.update { current ->
                    val filtered = current.selectedCategory?.let { cat ->
                        items.filter { it.category == cat }
                    } ?: items
                    current.copy(
                        allDeliverables = items,
                        filteredDeliverables = filtered,
                        approvedCount = items.count { !it.isLockedForQa },
                        lockedCount = items.count { it.isLockedForQa },
                        offlineReadyCount = items.count { it.isDownloadedOffline && !it.isLockedForQa }
                    )
                }
            }
        }
    }

    fun selectCategory(category: DeliverableType?) {
        _uiState.update { current ->
            val filtered = category?.let { cat ->
                current.allDeliverables.filter { it.category == cat }
            } ?: current.allDeliverables
            current.copy(selectedCategory = category, filteredDeliverables = filtered)
        }
    }

    fun downloadAuthenticated(
        deliverableId: String,
        vaultDirectory: File,
        authSessionToken: String = ACTIVE_CLIENT_SESSION_TOKEN
    ) {
        viewModelScope.launch {
            val result = vaultRepository.downloadDeliverableAuthenticated(
                deliverableId = deliverableId,
                authSessionToken = authSessionToken,
                vaultDirectory = vaultDirectory
            )
            result.onSuccess { updated ->
                _uiState.update {
                    it.copy(
                        errorMessage = null,
                        statusMessage = "${updated.fileName} downloaded for offline viewing."
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        errorMessage = err.message ?: "Unable to download deliverable.",
                        statusMessage = null
                    )
                }
            }
        }
    }

    fun openOfflineViewer(deliverableId: String) {
        viewModelScope.launch {
            val result = vaultRepository.verifyCanViewDeliverable(deliverableId)
            result.onSuccess { deliverable ->
                val content = deliverable.localFilePath?.let { path ->
                    runCatching { File(path).readText() }.getOrNull()
                } ?: deliverable.previewSummary
                _uiState.update {
                    it.copy(
                        activeViewerDeliverable = deliverable,
                        activeViewerContent = content,
                        errorMessage = null
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        errorMessage = err.message ?: "Deliverable locked under QA review."
                    )
                }
            }
        }
    }

    fun closeOfflineViewer() {
        _uiState.update {
            it.copy(activeViewerDeliverable = null, activeViewerContent = null)
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(errorMessage = null, statusMessage = null) }
    }

    companion object {
        const val ACTIVE_CLIENT_SESSION_TOKEN = "proclarity_client_verified_session"
    }
}
