package com.example.ui.recommender

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.model.CurrencyFormatter
import com.example.domain.model.ExperienceBand
import com.example.domain.model.PrimaryGoal
import com.example.ui.components.DeliverableBulletRow
import com.example.ui.components.PriceDisplayPill
import com.example.ui.components.SectionHeaderRow

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TierRecommenderScreen(
    viewModel: TierRecommenderViewModel,
    onExploreCatalog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val recommendation = uiState.recommendation

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("tier_recommender_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item(key = "recommender_header") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.recommender_title),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = stringResource(R.string.recommender_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }

        item(key = "recommender_exp_section") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SectionHeaderRow(
                    title = "1. Career Experience Band",
                    countBadge = uiState.selectedExperience.yearsLabel
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ExperienceBand.entries.forEach { band ->
                        val selected = uiState.selectedExperience == band
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.selectExperience(band) },
                            label = { Text("${band.label} (${band.yearsLabel})") },
                            modifier = Modifier.testTag("exp_chip_${band.name}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                            )
                        )
                    }
                }
            }
        }

        item(key = "recommender_goal_section") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SectionHeaderRow(
                    title = "2. Primary Advisory Objective",
                    countBadge = "5 pathways"
                )
                PrimaryGoal.entries.forEach { goal ->
                    val selected = uiState.selectedGoal == goal
                    Card(
                        onClick = { viewModel.selectGoal(goal) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("goal_card_${goal.name}"),
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        ),
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = goal.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = goal.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item(key = "recommender_intl_toggle") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Public,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Column {
                            Text(
                                text = "Global Corridor Positioning (UK / US / UAE)",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Add board dossier, branding, or international expansion modules.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = uiState.needsInternationalPositioning,
                        onCheckedChange = viewModel::setInternationalPositioning,
                        modifier = Modifier.testTag("intl_positioning_switch")
                    )
                }
            }
        }

        item(key = "recommender_result_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .testTag("recommended_result_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.tertiary),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "RECOMMENDED PRESCRIPTION",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        recommendation.estimatedInvestmentKobo?.let { kobo ->
                            PriceDisplayPill(
                                primaryNaira = CurrencyFormatter.formatNairaFromKobo(kobo),
                                indicativeUsd = CurrencyFormatter.formatIndicativeUsdFromKobo(kobo),
                                emphasized = true
                            )
                        }
                    }

                    recommendation.recommendedTier?.let { tier ->
                        Text(
                            text = "${tier.name} Tier (${tier.experienceRange})",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Turnaround: ${tier.turnaroundTime}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    Text(
                        text = recommendation.rationale,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    recommendation.recommendedTier?.let { tier ->
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Text(
                            text = "Core Tier Deliverables",
                            style = MaterialTheme.typography.titleSmall
                        )
                        tier.deliverables.forEach { item ->
                            DeliverableBulletRow(text = item)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = viewModel::reset,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("recommender_reset_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Reset")
                        }
                        Button(
                            onClick = onExploreCatalog,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("View Full Catalog")
                        }
                    }
                }
            }
        }

        if (recommendation.recommendedModules.isNotEmpty()) {
            item(key = "rec_modules_header") {
                SectionHeaderRow(
                    title = "Recommended À La Carte Modules",
                    countBadge = "${recommendation.recommendedModules.size} selected",
                    modifier = Modifier.widthIn(max = 720.dp)
                )
            }
            items(
                items = recommendation.recommendedModules,
                key = { "rec_mod_${it.id}" }
            ) { mod ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(mod.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                mod.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        PriceDisplayPill(
                            primaryNaira = CurrencyFormatter.formatNairaFromKobo(mod.priceKobo),
                            indicativeUsd = CurrencyFormatter.formatIndicativeUsdFromKobo(mod.priceKobo)
                        )
                    }
                }
            }
        }

        if (recommendation.recommendedOrgServices.isNotEmpty()) {
            item(key = "rec_org_header") {
                SectionHeaderRow(
                    title = "Recommended Organisational Lines",
                    countBadge = "${recommendation.recommendedOrgServices.size} lines",
                    modifier = Modifier.widthIn(max = 720.dp)
                )
            }
            items(
                items = recommendation.recommendedOrgServices,
                key = { "rec_org_${it.id}" }
            ) { line ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(line.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                line.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        PriceDisplayPill(
                            primaryNaira = line.priceDisplayLabel,
                            indicativeUsd = line.startingPriceKobo?.let {
                                CurrencyFormatter.formatIndicativeUsdFromKobo(it)
                            }
                        )
                    }
                }
            }
        }

        item(key = "recommender_bottom_spacer") {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
