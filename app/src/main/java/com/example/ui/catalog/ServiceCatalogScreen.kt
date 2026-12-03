package com.example.ui.catalog

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.model.AlaCarteModule
import com.example.domain.model.CatalogSection
import com.example.domain.model.CurrencyFormatter
import com.example.domain.model.IndividualTier
import com.example.domain.model.IndividualTierId
import com.example.domain.model.OrganisationalServiceLine
import com.example.domain.model.SponsorshipTier
import com.example.ui.components.DeliverableBulletRow
import com.example.ui.components.PriceDisplayPill
import com.example.ui.components.ProClarityHeroBanner
import com.example.ui.components.SectionHeaderRow

@Composable
fun ServiceCatalogScreen(
    viewModel: ServiceCatalogViewModel,
    onOpenRecommender: () -> Unit,
    onOpenSponsorWithPreset: (SponsorshipTier) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("service_catalog_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item(key = "catalog_hero") {
            ProClarityHeroBanner(
                backgroundResId = R.drawable.img_catalog_hero_1796168683061,
                eyebrow = stringResource(R.string.brand_full_name),
                title = stringResource(R.string.catalog_hero_title),
                subtitle = stringResource(R.string.catalog_hero_subtitle),
                trailingBadge = "₦1,354 / $1",
                modifier = Modifier.widthIn(max = 720.dp)
            )
        }

        item(key = "catalog_search") {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::updateSearchQuery,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .testTag("catalog_search_input"),
                placeholder = { Text(stringResource(R.string.catalog_search_hint)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search catalog"
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear search"
                            )
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium
            )
        }

        item(key = "catalog_section_chips") {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = CatalogSection.entries,
                    key = { it.name }
                ) { section ->
                    val selected = uiState.selectedSection == section
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.selectSection(section) },
                        label = { Text(section.label) },
                        modifier = Modifier.testTag("section_chip_${section.name}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
        }

        if (!uiState.hasResults) {
            item(key = "catalog_empty") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "No matching services",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Try searching for DISC, NRS 2026, Dossier, or Pathfinder.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(onClick = {
                            viewModel.updateSearchQuery("")
                            viewModel.selectSection(CatalogSection.ALL)
                        }) {
                            Text("Reset Filters")
                        }
                    }
                }
            }
        }

        if (uiState.individualTiers.isNotEmpty()) {
            item(key = "header_individual") {
                SectionHeaderRow(
                    title = "Individual Advisory Tiers",
                    countBadge = "${uiState.individualTiers.size} tiers",
                    modifier = Modifier.widthIn(max = 720.dp)
                )
            }
            items(
                items = uiState.individualTiers,
                key = { it.id }
            ) { tier ->
                IndividualTierCard(
                    tier = tier,
                    expanded = uiState.expandedItemId == tier.id,
                    onToggleExpand = { viewModel.toggleExpandedItem(tier.id) },
                    onOpenRecommender = onOpenRecommender,
                    modifier = Modifier.widthIn(max = 720.dp)
                )
            }
        }

        if (uiState.alaCarteModules.isNotEmpty()) {
            item(key = "header_alacarte") {
                SectionHeaderRow(
                    title = "À La Carte Specialist Modules",
                    countBadge = "${uiState.alaCarteModules.size} modules",
                    modifier = Modifier.widthIn(max = 720.dp)
                )
            }
            items(
                items = uiState.alaCarteModules,
                key = { it.id }
            ) { module ->
                AlaCarteModuleCard(
                    module = module,
                    expanded = uiState.expandedItemId == module.id,
                    onToggleExpand = { viewModel.toggleExpandedItem(module.id) },
                    modifier = Modifier.widthIn(max = 720.dp)
                )
            }
        }

        if (uiState.organisationalServices.isNotEmpty()) {
            item(key = "header_organisational") {
                SectionHeaderRow(
                    title = "Organisational Service Lines",
                    countBadge = "${uiState.organisationalServices.size} lines",
                    modifier = Modifier.widthIn(max = 720.dp)
                )
            }
            items(
                items = uiState.organisationalServices,
                key = { it.id }
            ) { serviceLine ->
                OrganisationalServiceCard(
                    serviceLine = serviceLine,
                    expanded = uiState.expandedItemId == serviceLine.id,
                    onToggleExpand = { viewModel.toggleExpandedItem(serviceLine.id) },
                    modifier = Modifier.widthIn(max = 720.dp)
                )
            }
        }

        if (uiState.sponsorshipTiers.isNotEmpty()) {
            item(key = "header_sponsorship") {
                SectionHeaderRow(
                    title = "Cohort Sponsorship Tiers",
                    countBadge = "${uiState.sponsorshipTiers.size} tiers",
                    modifier = Modifier.widthIn(max = 720.dp)
                )
            }
            items(
                items = uiState.sponsorshipTiers,
                key = { it.id }
            ) { sponsorTier ->
                SponsorshipReferenceCard(
                    tier = sponsorTier,
                    onSimulateClick = { onOpenSponsorWithPreset(sponsorTier) },
                    modifier = Modifier.widthIn(max = 720.dp)
                )
            }
        }

        item(key = "catalog_bottom_spacer") {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun IndividualTierCard(
    tier: IndividualTier,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenRecommender: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isFlagship = tier.tierId == IndividualTierId.PREMIUM
    val isPopular = tier.tierId == IndividualTierId.PRO

    Card(
        onClick = onToggleExpand,
        modifier = modifier
            .fillMaxWidth()
            .testTag("catalog_card_${tier.id}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isFlagship || isPopular) 1.5.dp else 1.dp,
            color = when {
                isFlagship -> MaterialTheme.colorScheme.tertiary
                isPopular -> MaterialTheme.colorScheme.secondary
                else -> MaterialTheme.colorScheme.outlineVariant
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isPopular || isFlagship) 3.dp else 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = tier.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            color = when {
                                isFlagship -> MaterialTheme.colorScheme.tertiaryContainer
                                isPopular -> MaterialTheme.colorScheme.secondaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = tier.experienceRange,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = tier.tagline,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                PriceDisplayPill(
                    primaryNaira = CurrencyFormatter.formatNairaFromKobo(tier.priceKobo),
                    indicativeUsd = CurrencyFormatter.formatIndicativeUsdFromKobo(tier.priceKobo),
                    emphasized = true
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccessTime,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${tier.turnaroundTime} · ${tier.consultationSummary}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Collapse deliverables" else "Expand deliverables",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = "Included Deliverables",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    tier.deliverables.forEach { item ->
                        DeliverableBulletRow(text = item)
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Ideal for: ${tier.idealFor}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    TextButton(
                        onClick = onOpenRecommender,
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Check Fit in Recommender")
                    }
                }
            }
        }
    }
}

@Composable
private fun AlaCarteModuleCard(
    module: AlaCarteModule,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onToggleExpand,
        modifier = modifier
            .fillMaxWidth()
            .testTag("catalog_card_${module.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = module.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = module.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                PriceDisplayPill(
                    primaryNaira = CurrencyFormatter.formatNairaFromKobo(module.priceKobo),
                    indicativeUsd = CurrencyFormatter.formatIndicativeUsdFromKobo(module.priceKobo)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Turnaround: ${module.turnaroundTime}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Collapse module details" else "Expand module details",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    module.deliverables.forEach { deliverable ->
                        DeliverableBulletRow(text = deliverable)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OrganisationalServiceCard(
    serviceLine: OrganisationalServiceLine,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onToggleExpand,
        modifier = modifier
            .fillMaxWidth()
            .testTag("catalog_card_${serviceLine.id}"),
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
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.BusinessCenter,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(8.dp).size(20.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = serviceLine.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = serviceLine.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                PriceDisplayPill(
                    primaryNaira = serviceLine.priceDisplayLabel,
                    indicativeUsd = serviceLine.startingPriceKobo?.let {
                        CurrencyFormatter.formatIndicativeUsdFromKobo(it)
                    }
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                serviceLine.complianceTags.forEach { tag ->
                    AssistChip(
                        onClick = onToggleExpand,
                        label = {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = "Engagement Scope",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    serviceLine.scopeItems.forEach { scope ->
                        DeliverableBulletRow(text = scope)
                    }
                }
            }
        }
    }
}

@Composable
private fun SponsorshipReferenceCard(
    tier: SponsorshipTier,
    onSimulateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("catalog_card_${tier.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WorkspacePremium,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = tier.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "${tier.badge} · ${tier.allocationSummary}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                PriceDisplayPill(
                    primaryNaira = CurrencyFormatter.formatNairaFromKobo(tier.totalPriceKobo),
                    indicativeUsd = CurrencyFormatter.formatIndicativeUsdFromKobo(tier.totalPriceKobo),
                    emphasized = true
                )
            }

            Text(
                text = tier.impactHighlight,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = onSimulateClick,
                modifier = Modifier.align(Alignment.End),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    imageVector = Icons.Filled.Groups,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text("Load in Sponsor Calculator")
            }
        }
    }
}
