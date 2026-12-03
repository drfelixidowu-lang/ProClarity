package com.example.ui.tracker

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LifecycleTimelineSeed
import com.example.data.LifecycleVaultRepository
import com.example.data.OfflineOnboardingRepository
import com.example.data.local.StrategyCallBookingEntity
import com.example.domain.model.EngagementMilestone
import com.example.domain.model.EngagementStage
import com.example.domain.model.StrategyCallDuration
import com.example.domain.model.TimelineMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class EngagementTrackerUiState(
    val selectedTimelineMode: TimelineMode = TimelineMode.INDIVIDUAL,
    val currentEngagementStage: EngagementStage = EngagementStage.ONBOARD,
    val activeTierName: String = "PRO",
    val individualMilestones: List<EngagementMilestone> = LifecycleTimelineSeed.buildIndividualMilestones(
        currentStage = EngagementStage.ONBOARD,
        hasBooking = false,
        hasApprovedDeliverables = false,
        hasSurvey = false
    ),
    val organisationalMilestones: List<EngagementMilestone> = LifecycleTimelineSeed.buildOrganisationalMilestones(2),
    val organisationalActiveStep: Int = 2,
    val bookings: List<StrategyCallBookingEntity> = emptyList(),
    val approvedDeliverableCount: Int = 0,
    val lockedDeliverableCount: Int = 0,
    val hasSubmittedSurvey: Boolean = false,
    val isBookingSheetOpen: Boolean = false,
    val bookingDuration: StrategyCallDuration = StrategyCallDuration.MIN_60,
    val bookingDate: String = LifecycleTimelineSeed.bookingDateOptions.first(),
    val bookingTimeSlot: String = LifecycleTimelineSeed.bookingTimeSlotOptions[1],
    val bookingPractitioner: String = LifecycleTimelineSeed.practitionerOptions.first(),
    val bookingAgendaNotes: String = "",
    val bookingStatusBanner: String? = null
) {
    val activeMilestones: List<EngagementMilestone>
        get() = when (selectedTimelineMode) {
            TimelineMode.INDIVIDUAL -> individualMilestones
            TimelineMode.ORGANISATIONAL -> organisationalMilestones
        }
}

class EngagementTrackerViewModel(
    private val onboardingRepository: OfflineOnboardingRepository,
    private val vaultRepository: LifecycleVaultRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EngagementTrackerUiState())
    val uiState: StateFlow<EngagementTrackerUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            vaultRepository.ensureDeliverablesSeeded()
        }
        viewModelScope.launch {
            combine(
                onboardingRepository.engagementFlow,
                vaultRepository.deliverablesFlow,
                vaultRepository.bookingsFlow,
                vaultRepository.latestSurveyFlow
            ) { engagement, deliverables, bookings, survey ->
                val stage = engagement?.stage ?: EngagementStage.ONBOARD
                val tier = engagement?.recommendedTierName ?: "PRO"
                val approved = deliverables.count { !it.isLockedForQa }
                val locked = deliverables.count { it.isLockedForQa }
                val hasBooking = bookings.isNotEmpty()
                val hasSurvey = survey != null

                val defaultDuration = when (tier.uppercase()) {
                    "MODEST" -> StrategyCallDuration.MIN_30
                    "PREMIUM" -> StrategyCallDuration.MIN_120
                    else -> StrategyCallDuration.MIN_60
                }

                _uiState.value.copy(
                    currentEngagementStage = stage,
                    activeTierName = tier,
                    individualMilestones = LifecycleTimelineSeed.buildIndividualMilestones(
                        currentStage = stage,
                        hasBooking = hasBooking,
                        hasApprovedDeliverables = approved > 0,
                        hasSurvey = hasSurvey
                    ),
                    bookings = bookings,
                    approvedDeliverableCount = approved,
                    lockedDeliverableCount = locked,
                    hasSubmittedSurvey = hasSurvey,
                    bookingDuration = if (_uiState.value.isBookingSheetOpen) {
                        _uiState.value.bookingDuration
                    } else {
                        defaultDuration
                    }
                )
            }.collectLatest { updated ->
                _uiState.value = updated
            }
        }
    }

    fun selectTimelineMode(mode: TimelineMode) {
        _uiState.update { it.copy(selectedTimelineMode = mode) }
    }

    fun setOrganisationalStep(step: Int) {
        val clamped = step.coerceIn(1, 7)
        _uiState.update {
            it.copy(
                organisationalActiveStep = clamped,
                organisationalMilestones = LifecycleTimelineSeed.buildOrganisationalMilestones(clamped)
            )
        }
    }

    fun openBookingSheet() {
        _uiState.update { it.copy(isBookingSheetOpen = true, bookingStatusBanner = null) }
    }

    fun dismissBookingSheet() {
        _uiState.update { it.copy(isBookingSheetOpen = false) }
    }

    fun selectBookingDuration(duration: StrategyCallDuration) {
        _uiState.update { it.copy(bookingDuration = duration) }
    }

    fun selectBookingDate(date: String) {
        _uiState.update { it.copy(bookingDate = date) }
    }

    fun selectBookingTimeSlot(slot: String) {
        _uiState.update { it.copy(bookingTimeSlot = slot) }
    }

    fun selectPractitioner(practitioner: String) {
        _uiState.update { it.copy(bookingPractitioner = practitioner) }
    }

    fun updateAgendaNotes(notes: String) {
        _uiState.update { it.copy(bookingAgendaNotes = notes) }
    }

    fun confirmStrategyCallBooking() {
        val current = _uiState.value
        viewModelScope.launch {
            val booking = vaultRepository.bookStrategyCall(
                duration = current.bookingDuration,
                dateLabel = current.bookingDate,
                timeSlotLabel = current.bookingTimeSlot,
                practitionerName = current.bookingPractitioner,
                agendaNotes = current.bookingAgendaNotes
            )
            _uiState.update {
                it.copy(
                    isBookingSheetOpen = false,
                    bookingAgendaNotes = "",
                    bookingStatusBanner = "Confirmed ${booking.durationMinutes}-min strategy call on ${booking.dateLabel} at ${booking.timeSlotLabel}."
                )
            }
        }
    }
}
