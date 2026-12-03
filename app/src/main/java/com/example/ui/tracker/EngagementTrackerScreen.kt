package com.example.ui.tracker

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Poll
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Timelapse
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.EngagementMilestone
import com.example.domain.model.MilestoneStatus
import com.example.domain.model.TimelineMode
import com.example.ui.components.SectionHeaderRow
import com.example.ui.theme.JetBrainsMonoFamily

@Composable
fun EngagementTrackerScreen(
    viewModel: EngagementTrackerViewModel,
    onOpenVault: () -> Unit,
    onOpenSurvey: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("engagement_tracker_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item(key = "tracker_header_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .testTag("tracker_header_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Engagement Milestones",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "${uiState.activeTierName} · ${uiState.currentEngagementStage.name}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = "Track SLA delivery windows, unlock QA-signed assets in your Vault, schedule debrief calls, and log Day-10 / 90-day / 6-month outcomes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.86f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onOpenVault,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("tracker_open_vault_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Vault (${uiState.approvedDeliverableCount}/${uiState.approvedDeliverableCount + uiState.lockedDeliverableCount})")
                        }
                        Button(
                            onClick = viewModel::openBookingSheet,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("tracker_open_booking_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiary,
                                contentColor = MaterialTheme.colorScheme.onTertiary
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Book Call")
                        }
                    }

                    OutlinedButton(
                        onClick = onOpenSurvey,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("tracker_open_survey_button"),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.5f))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Poll,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (uiState.hasSubmittedSurvey) {
                                "Outcome Follow-Up Submitted · View / Update"
                            } else {
                                "Complete Outcome Follow-Up Survey (CSAT / NPS)"
                            },
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }

        uiState.bookingStatusBanner?.let { banner ->
            item(key = "tracker_booking_banner") {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = banner,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.testTag("booking_confirmed_banner")
                        )
                    }
                }
            }
        }

        if (uiState.bookings.isNotEmpty()) {
            item(key = "tracker_latest_booking") {
                val latest = uiState.bookings.first()
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .testTag("latest_booking_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Scheduled: ${latest.durationMinutes}-min Strategy Call",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${latest.dateLabel} · ${latest.timeSlotLabel} · ${latest.practitionerName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = latest.statusLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        item(key = "tracker_timeline_mode_selector") {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = TimelineMode.entries,
                    key = { it.name }
                ) { mode ->
                    FilterChip(
                        selected = uiState.selectedTimelineMode == mode,
                        onClick = { viewModel.selectTimelineMode(mode) },
                        label = { Text(mode.label) },
                        modifier = Modifier.testTag("timeline_mode_${mode.name}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
        }

        if (uiState.selectedTimelineMode == TimelineMode.ORGANISATIONAL) {
            item(key = "tracker_org_step_selector") {
                SectionHeaderRow(
                    title = "Organisational Delivery Timeline",
                    countBadge = "Stage ${uiState.organisationalActiveStep} of 7",
                    modifier = Modifier.widthIn(max = 720.dp)
                )
            }
        } else {
            item(key = "tracker_ind_header") {
                SectionHeaderRow(
                    title = "Individual Delivery Timeline (Days 1–10)",
                    countBadge = "8 stages",
                    modifier = Modifier.widthIn(max = 720.dp)
                )
            }
        }

        items(
            items = uiState.activeMilestones,
            key = { it.id }
        ) { milestone ->
            MilestoneTimelineCard(
                milestone = milestone,
                onClick = {
                    if (uiState.selectedTimelineMode == TimelineMode.ORGANISATIONAL) {
                        viewModel.setOrganisationalStep(milestone.stepNumber)
                    }
                },
                modifier = Modifier.widthIn(max = 720.dp)
            )
        }

        item(key = "tracker_bottom_spacer") {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (uiState.isBookingSheetOpen) {
        StrategyCallBookingSheet(
            selectedDuration = uiState.bookingDuration,
            selectedDate = uiState.bookingDate,
            selectedTimeSlot = uiState.bookingTimeSlot,
            selectedPractitioner = uiState.bookingPractitioner,
            agendaNotes = uiState.bookingAgendaNotes,
            onSelectDuration = viewModel::selectBookingDuration,
            onSelectDate = viewModel::selectBookingDate,
            onSelectTimeSlot = viewModel::selectBookingTimeSlot,
            onSelectPractitioner = viewModel::selectPractitioner,
            onUpdateAgendaNotes = viewModel::updateAgendaNotes,
            onConfirmBooking = viewModel::confirmStrategyCallBooking,
            onDismiss = viewModel::dismissBookingSheet
        )
    }
}

@Composable
private fun MilestoneTimelineCard(
    milestone: EngagementMilestone,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = when (milestone.status) {
        MilestoneStatus.COMPLETED -> MaterialTheme.colorScheme.secondary
        MilestoneStatus.IN_PROGRESS -> MaterialTheme.colorScheme.tertiary
        MilestoneStatus.UPCOMING -> MaterialTheme.colorScheme.outlineVariant
    }

    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("milestone_card_${milestone.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (milestone.status == MilestoneStatus.IN_PROGRESS) 1.5.dp else 1.dp,
            color = borderColor
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = when (milestone.status) {
                            MilestoneStatus.COMPLETED -> Icons.Filled.CheckCircle
                            MilestoneStatus.IN_PROGRESS -> Icons.Filled.Timelapse
                            MilestoneStatus.UPCOMING -> Icons.Filled.RadioButtonUnchecked
                        },
                        contentDescription = milestone.status.label,
                        tint = when (milestone.status) {
                            MilestoneStatus.COMPLETED -> MaterialTheme.colorScheme.secondary
                            MilestoneStatus.IN_PROGRESS -> MaterialTheme.colorScheme.tertiary
                            MilestoneStatus.UPCOMING -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "${milestone.stepNumber}. ${milestone.title}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    color = when (milestone.status) {
                        MilestoneStatus.COMPLETED -> MaterialTheme.colorScheme.secondaryContainer
                        MilestoneStatus.IN_PROGRESS -> MaterialTheme.colorScheme.tertiaryContainer
                        MilestoneStatus.UPCOMING -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = milestone.slaCountdownLabel,
                            fontFamily = JetBrainsMonoFamily,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }

            Text(
                text = milestone.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "${milestone.code} · Window: ${milestone.slaWindow}",
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
