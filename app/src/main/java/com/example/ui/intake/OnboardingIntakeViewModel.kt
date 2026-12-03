package com.example.ui.intake

import android.content.ContentResolver
import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.OfflineOnboardingRepository
import com.example.domain.model.CvAttachmentMetadata
import com.example.domain.model.EngagementStage
import com.example.domain.model.TargetMarket
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class OnboardingIntakeUiState(
    val experienceYearsInput: String = "5",
    val roleInput: String = "",
    val targetRoles: List<String> = emptyList(),
    val selectedMarkets: Set<TargetMarket> = setOf(TargetMarket.NG),
    val cvAttachment: CvAttachmentMetadata? = null,
    val cvErrorMessage: String? = null,
    val formValidationError: String? = null,
    val engagementStage: EngagementStage = EngagementStage.ONBOARD,
    val pendingSyncCount: Int = 0,
    val isSaving: Boolean = false,
    val lastSavedMessage: String? = null
) {
    val parsedExperienceYears: Int
        get() = experienceYearsInput.toIntOrNull()?.coerceIn(0, 60) ?: 0

    val alignedTierLabel: String
        get() = when {
            parsedExperienceYears <= 3 -> "MODEST (0–3 yrs)"
            parsedExperienceYears <= 8 -> "PRO (4–8 yrs)"
            else -> "PREMIUM (8+ yrs)"
        }
}

class OnboardingIntakeViewModel(
    private val repository: OfflineOnboardingRepository,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle()
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        OnboardingIntakeUiState(
            experienceYearsInput = savedStateHandle[KEY_EXP_YEARS] ?: "5",
            roleInput = savedStateHandle[KEY_ROLE_DRAFT] ?: "",
            targetRoles = savedStateHandle.get<ArrayList<String>>(KEY_ROLES)?.toList() ?: emptyList(),
            selectedMarkets = savedStateHandle.get<ArrayList<String>>(KEY_MARKETS)
                ?.mapNotNull { code -> TargetMarket.entries.firstOrNull { it.code == code } }
                ?.toSet()
                ?.ifEmpty { setOf(TargetMarket.NG) }
                ?: setOf(TargetMarket.NG)
        )
    )
    val uiState: StateFlow<OnboardingIntakeUiState> = _uiState.asStateFlow()

    private var hasHydratedFromRoom = false

    init {
        viewModelScope.launch {
            combine(
                repository.profileFlow,
                repository.engagementFlow,
                repository.pendingOutboxCountFlow
            ) { profile, engagement, pendingCount ->
                Triple(profile, engagement, pendingCount)
            }.collectLatest { (profile, engagement, pendingCount) ->
                _uiState.update { current ->
                    val shouldHydrateFields = profile != null && !hasHydratedFromRoom
                    if (shouldHydrateFields) {
                        hasHydratedFromRoom = true
                    }
                    val restoredCv = profile?.let { p ->
                        if (p.cvUri != null && p.cvFileName != null && p.cvMimeType != null) {
                            CvAttachmentMetadata(
                                uriString = p.cvUri,
                                fileName = p.cvFileName,
                                mimeType = p.cvMimeType,
                                sizeBytes = p.cvSizeBytes ?: 0L
                            )
                        } else null
                    }

                    current.copy(
                        experienceYearsInput = if (shouldHydrateFields) {
                            profile!!.experienceYears.toString()
                        } else current.experienceYearsInput,
                        targetRoles = if (shouldHydrateFields && profile!!.targetRoles.isNotEmpty()) {
                            profile.targetRoles
                        } else current.targetRoles,
                        selectedMarkets = if (shouldHydrateFields && profile!!.targetMarkets.isNotEmpty()) {
                            profile.targetMarkets.mapNotNull { code ->
                                TargetMarket.entries.firstOrNull { it.code == code }
                            }.toSet().ifEmpty { setOf(TargetMarket.NG) }
                        } else current.selectedMarkets,
                        cvAttachment = if (shouldHydrateFields) restoredCv else current.cvAttachment,
                        engagementStage = engagement?.stage ?: EngagementStage.ONBOARD,
                        pendingSyncCount = pendingCount
                    )
                }
            }
        }
    }

    fun updateExperienceYearsInput(raw: String) {
        val digitsOnly = raw.filter { it.isDigit() }.take(2)
        savedStateHandle[KEY_EXP_YEARS] = digitsOnly
        _uiState.update {
            it.copy(
                experienceYearsInput = digitsOnly,
                formValidationError = null,
                lastSavedMessage = null
            )
        }
    }

    fun adjustExperienceYears(delta: Int) {
        val updated = (_uiState.value.parsedExperienceYears + delta).coerceIn(0, 60).toString()
        updateExperienceYearsInput(updated)
    }

    fun updateRoleInput(value: String) {
        savedStateHandle[KEY_ROLE_DRAFT] = value
        _uiState.update { it.copy(roleInput = value, formValidationError = null) }
    }

    fun addTargetRole(role: String? = null) {
        val candidate = (role ?: _uiState.value.roleInput).trim()
        if (candidate.isEmpty()) return
        _uiState.update { current ->
            val updated = (current.targetRoles + candidate).distinct()
            savedStateHandle[KEY_ROLES] = ArrayList(updated)
            savedStateHandle[KEY_ROLE_DRAFT] = ""
            current.copy(
                roleInput = if (role == null) "" else current.roleInput,
                targetRoles = updated,
                formValidationError = null,
                lastSavedMessage = null
            )
        }
    }

    fun removeTargetRole(role: String) {
        _uiState.update { current ->
            val updated = current.targetRoles.filterNot { it == role }
            savedStateHandle[KEY_ROLES] = ArrayList(updated)
            current.copy(targetRoles = updated, lastSavedMessage = null)
        }
    }

    fun toggleMarket(market: TargetMarket) {
        _uiState.update { current ->
            val updated = current.selectedMarkets.toMutableSet().apply {
                if (contains(market)) remove(market) else add(market)
            }.toSet()
            savedStateHandle[KEY_MARKETS] = ArrayList(updated.map { it.code })
            current.copy(
                selectedMarkets = updated,
                formValidationError = null,
                lastSavedMessage = null
            )
        }
    }

    fun handleDocumentPicked(uri: Uri?, contentResolver: ContentResolver) {
        when (val result = CvDocumentValidator.validateAndInspect(uri, contentResolver)) {
            is CvValidationResult.Cancelled -> {
                // Null-URI guard: preserve existing attachment cleanly
                _uiState.update { it.copy(cvErrorMessage = null) }
            }
            is CvValidationResult.Valid -> {
                _uiState.update {
                    it.copy(
                        cvAttachment = result.metadata,
                        cvErrorMessage = null,
                        lastSavedMessage = null
                    )
                }
            }
            is CvValidationResult.Invalid -> {
                _uiState.update { it.copy(cvErrorMessage = result.message) }
            }
        }
    }

    fun setCvErrorMessage(message: String?) {
        _uiState.update { it.copy(cvErrorMessage = message) }
    }

    fun clearCvAttachment() {
        _uiState.update { it.copy(cvAttachment = null, cvErrorMessage = null) }
    }

    fun saveIntake(
        advanceToAssessment: Boolean,
        onSavedAndAdvance: () -> Unit = {}
    ) {
        val current = _uiState.value
        val rolesWithPending = if (current.roleInput.isNotBlank()) {
            (current.targetRoles + current.roleInput.trim()).distinct()
        } else {
            current.targetRoles
        }

        if (current.experienceYearsInput.isBlank()) {
            _uiState.update {
                it.copy(formValidationError = "Enter your years of professional experience.")
            }
            return
        }
        if (rolesWithPending.isEmpty()) {
            _uiState.update {
                it.copy(formValidationError = "Add at least one target role for calibration.")
            }
            return
        }
        if (current.selectedMarkets.isEmpty()) {
            _uiState.update {
                it.copy(formValidationError = "Select at least one target market (NG, UK, US, or AE).")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, formValidationError = null) }
            val engagement = repository.saveOnboardingProfile(
                experienceYears = current.parsedExperienceYears,
                targetRoles = rolesWithPending,
                targetMarkets = current.selectedMarkets.map { it.code },
                cvAttachment = current.cvAttachment,
                advanceToAssess = advanceToAssessment
            )
            hasHydratedFromRoom = true
            savedStateHandle[KEY_ROLES] = ArrayList(rolesWithPending)
            savedStateHandle[KEY_ROLE_DRAFT] = ""

            _uiState.update {
                it.copy(
                    isSaving = false,
                    targetRoles = rolesWithPending,
                    roleInput = "",
                    engagementStage = engagement.stage,
                    lastSavedMessage = if (advanceToAssessment) {
                        "Profile saved offline. Engagement stage: ${engagement.stage.label}."
                    } else {
                        "Intake saved locally & queued for background sync."
                    }
                )
            }
            if (advanceToAssessment) {
                onSavedAndAdvance()
            }
        }
    }

    fun triggerSyncNow() {
        repository.triggerManualSync()
    }

    companion object {
        private const val KEY_EXP_YEARS = "intake_exp_years"
        private const val KEY_ROLE_DRAFT = "intake_role_draft"
        private const val KEY_ROLES = "intake_roles"
        private const val KEY_MARKETS = "intake_markets"
    }
}
