package com.example.ui.sponsor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.SponsorCohortSummary
import com.example.ui.components.SectionHeaderRow
import com.example.ui.theme.JetBrainsMonoFamily
import java.util.Locale

@Composable
fun SponsorDashboardScreen(
    viewModel: SponsorDashboardViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val cohort = uiState.activeCohort

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("sponsor_dashboard_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item(key = "sponsor_dash_header") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Sponsor Cohort Dashboard",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Icon(
                            imageVector = Icons.Filled.BarChart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Text(
                        text = "Real-time aggregate cohort progression, regional demographics, CSAT/NPS benchmarks, and 90-day / 6-month placement ROI.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.86f)
                    )
                }
            }
        }

        if (cohort != null) {
            item(key = "sponsor_ndpa_privacy_guard") {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .testTag("sponsor_ndpa_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "NDPA Privacy Guard",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = cohort.ndpaComplianceStatement,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            item(key = "sponsor_cohort_selector") {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = uiState.cohorts,
                        key = { it.cohortId }
                    ) { item ->
                        FilterChip(
                            selected = item.cohortId == cohort.cohortId,
                            onClick = { viewModel.selectCohort(item.cohortId) },
                            label = { Text(item.cohortName) },
                            modifier = Modifier.testTag("cohort_chip_${item.cohortId}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
            }

            item(key = "sponsor_cohort_progress_card") {
                AggregateProgressCard(
                    cohort = cohort,
                    modifier = Modifier.widthIn(max = 720.dp)
                )
            }

            item(key = "sponsor_outcome_kpis_card") {
                OutcomeKpisCard(
                    cohort = cohort,
                    modifier = Modifier.widthIn(max = 720.dp)
                )
            }

            item(key = "sponsor_gender_card") {
                GenderBreakdownCard(
                    cohort = cohort,
                    modifier = Modifier.widthIn(max = 720.dp)
                )
            }

            item(key = "sponsor_location_card") {
                LocationBreakdownCard(
                    cohort = cohort,
                    modifier = Modifier.widthIn(max = 720.dp)
                )
            }

            item(key = "sponsor_placement_indicators_card") {
                PlacementIndicatorsCard(
                    cohort = cohort,
                    modifier = Modifier.widthIn(max = 720.dp)
                )
            }
        }

        item(key = "sponsor_dash_bottom_spacer") {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun AggregateProgressCard(
    cohort: SponsorCohortSummary,
    modifier: Modifier = Modifier
) {
    val completedColor = MaterialTheme.colorScheme.secondary
    val inProgressColor = MaterialTheme.colorScheme.tertiary
    val onboardedColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("sponsor_progress_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SectionHeaderRow(
                title = cohort.sponsorOrganisation,
                countBadge = "${cohort.totalEnrolled} seats"
            )
            Text(
                text = cohort.tierMixSummary,
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(18.dp)
            ) {
                val total = cohort.totalEnrolled.coerceAtLeast(1).toFloat()
                val completedW = size.width * (cohort.completedCount / total)
                val progressW = size.width * (cohort.inProgressCount / total)
                val onboardedW = (size.width - completedW - progressW).coerceAtLeast(0f)

                drawRoundRect(
                    color = onboardedColor,
                    topLeft = Offset.Zero,
                    size = Size(size.width, size.height),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                if (completedW > 0f) {
                    drawRoundRect(
                        color = completedColor,
                        topLeft = Offset.Zero,
                        size = Size(completedW, size.height),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                }
                if (progressW > 0f) {
                    drawRect(
                        color = inProgressColor,
                        topLeft = Offset(completedW, 0f),
                        size = Size(progressW, size.height)
                    )
                }
                if (onboardedW > 0f) {
                    drawRect(
                        color = onboardedColor,
                        topLeft = Offset(completedW + progressW, 0f),
                        size = Size(onboardedW, size.height)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricStatPill("Completed", "${cohort.completedCount} (${String.format(Locale.US, "%.0f%%", cohort.averageCompletionPercent)})", completedColor)
                MetricStatPill("In Progress", "${cohort.inProgressCount}", inProgressColor)
                MetricStatPill("Onboarded", "${cohort.onboardedCount}", MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun OutcomeKpisCard(
    cohort: SponsorCohortSummary,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("sponsor_kpis_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SectionHeaderRow(
                title = "CSAT / NPS & Placement Benchmarks",
                countBadge = "n=${cohort.surveyResponseCount} responses"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KpiBox(
                    label = "Day-10 CSAT",
                    value = String.format(Locale.US, "%.1f / 5.0", cohort.csatAverage),
                    modifier = Modifier.weight(1f).testTag("kpi_csat_avg")
                )
                KpiBox(
                    label = "Cohort NPS",
                    value = if (cohort.npsScore >= 0) "+${cohort.npsScore}" else "${cohort.npsScore}",
                    modifier = Modifier.weight(1f).testTag("kpi_nps_avg")
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KpiBox(
                    label = "90-Day Interviews",
                    value = String.format(Locale.US, "%.1f%%", cohort.ninetyDayConversionPercent),
                    modifier = Modifier.weight(1f).testTag("kpi_90d_conversion")
                )
                KpiBox(
                    label = "6-Mo Placement",
                    value = String.format(Locale.US, "%.1f%%", cohort.sixMonthPlacementPercent),
                    modifier = Modifier.weight(1f).testTag("kpi_6m_placement")
                )
            }
        }
    }
}

@Composable
private fun GenderBreakdownCard(
    cohort: SponsorCohortSummary,
    modifier: Modifier = Modifier
) {
    val sliceColors = listOf(
        MaterialTheme.colorScheme.secondary,
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.tertiary
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("sponsor_gender_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SectionHeaderRow(
                title = "Gender Percentage (Aggregate)",
                countBadge = "NDPA Anonymised"
            )
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
            ) {
                var offsetX = 0f
                cohort.genderBreakdown.forEachIndexed { idx, slice ->
                    val w = size.width * (slice.percentage / 100f)
                    if (w > 0f) {
                        drawRect(
                            color = sliceColors.getOrElse(idx) { Color.Gray },
                            topLeft = Offset(offsetX, 0f),
                            size = Size(w, size.height)
                        )
                        offsetX += w
                    }
                }
            }
            cohort.genderBreakdown.forEach { slice ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(slice.label, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "${String.format(Locale.US, "%.1f%%", slice.percentage)} (${slice.count})",
                        fontFamily = JetBrainsMonoFamily,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun LocationBreakdownCard(
    cohort: SponsorCohortSummary,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("sponsor_location_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeaderRow(
                    title = "State & Country Breakdown",
                    countBadge = "${cohort.locationBreakdown.size} regions",
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Filled.Public,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp)
                )
            }
            cohort.locationBreakdown.forEach { loc ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${loc.regionLabel} (${loc.countryCode})",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "${String.format(Locale.US, "%.1f%%", loc.percentage)} · ${loc.count}",
                            fontFamily = JetBrainsMonoFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (loc.percentage / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.secondary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun PlacementIndicatorsCard(
    cohort: SponsorCohortSummary,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("sponsor_placement_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "6-Month Placement & Retention Indicators",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Text(
                text = "Verified 6-Month Retention Rate: ${String.format(Locale.US, "%.1f%%", cohort.sixMonthRetentionPercent)}",
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            HorizontalDivider()
            cohort.placementIndicators.forEach { indicator ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(indicator.outcomeLabel, style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = "${String.format(Locale.US, "%.1f%%", indicator.percentage)} (${indicator.count})",
                        fontFamily = JetBrainsMonoFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricStatPill(label: String, value: String, accentColor: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFamily,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = accentColor
        )
    }
}

@Composable
private fun KpiBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
