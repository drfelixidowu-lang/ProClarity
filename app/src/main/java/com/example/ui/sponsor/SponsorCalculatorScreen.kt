package com.example.ui.sponsor

import android.content.Intent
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.ProClarityCatalogSeed
import com.example.domain.model.CohortMouDraft
import com.example.domain.model.CurrencyFormatter
import com.example.ui.components.PriceDisplayPill
import com.example.ui.components.ProClarityHeroBanner
import com.example.ui.components.SectionHeaderRow
import com.example.ui.theme.JetBrainsMonoFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SponsorCalculatorScreen(
    viewModel: SponsorCalculatorViewModel,
    onOpenSponsorDashboard: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("sponsor_calculator_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item(key = "sponsor_hero") {
            ProClarityHeroBanner(
                backgroundResId = R.drawable.img_sponsor_hero_1796168682939,
                eyebrow = "Cohort Philanthropy & CSR",
                title = stringResource(R.string.sponsor_title),
                subtitle = stringResource(R.string.sponsor_subtitle),
                trailingBadge = "FX ₦1,354/$1",
                modifier = Modifier.widthIn(max = 720.dp)
            )
        }

        item(key = "sponsor_total_summary_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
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
                            text = "TOTAL COHORT INVESTMENT",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        TextButton(
                            onClick = viewModel::resetCounters,
                            modifier = Modifier.testTag("sponsor_reset_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.RestartAlt,
                                contentDescription = "Reset counters",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Reset",
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }

                    Text(
                        text = uiState.formattedNaira,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("sponsor_total_naira")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.28f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "Indicative ${uiState.formattedUsd} USD (@ ₦1,354/$1)",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                                    .testTag("sponsor_total_usd")
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Groups,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${uiState.directBeneficiaries} seats · ${uiState.workshopCount} workshops",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.testTag("sponsor_beneficiaries_count")
                            )
                        }
                    }
                }
            }
        }

        item(key = "sponsor_presets_section") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SectionHeaderRow(
                    title = "Sponsorship Tier Presets",
                    countBadge = "${uiState.sponsorshipTiers.size} presets"
                )
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sponsor_preset_row"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = uiState.sponsorshipTiers,
                        key = { it.id }
                    ) { tier ->
                        val selected = uiState.activePresetId == tier.id
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.applyPreset(tier) },
                            label = { Text("${tier.name} (${tier.allocationSummary})") },
                            modifier = Modifier.testTag("preset_chip_${tier.id}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.tertiary,
                                selectedLabelColor = MaterialTheme.colorScheme.onTertiary
                            )
                        )
                    }
                }
            }
        }

        item(key = "counter_modest") {
            SponsorAllocationCounterCard(
                title = "MODEST Seats",
                subtitle = "0–3 yrs · ₦75,000 / seat",
                count = uiState.modestCount,
                subtotalKobo = uiState.modestSubtotalKobo,
                stepDelta = 10,
                onIncrement = { viewModel.incrementModest(it) },
                onDecrement = { viewModel.incrementModest(-it) },
                tagPrefix = "counter_modest",
                modifier = Modifier.widthIn(max = 720.dp)
            )
        }

        item(key = "counter_pro") {
            SponsorAllocationCounterCard(
                title = "PRO Seats",
                subtitle = "4–8 yrs · ₦185,000 / seat",
                count = uiState.proCount,
                subtotalKobo = uiState.proSubtotalKobo,
                stepDelta = 5,
                onIncrement = { viewModel.incrementPro(it) },
                onDecrement = { viewModel.incrementPro(-it) },
                tagPrefix = "counter_pro",
                modifier = Modifier.widthIn(max = 720.dp)
            )
        }

        item(key = "counter_premium") {
            SponsorAllocationCounterCard(
                title = "PREMIUM Seats",
                subtitle = "8+ yrs / C-suite · ₦425,000 / seat",
                count = uiState.premiumCount,
                subtotalKobo = uiState.premiumSubtotalKobo,
                stepDelta = 1,
                onIncrement = { viewModel.incrementPremium(it) },
                onDecrement = { viewModel.incrementPremium(-it) },
                tagPrefix = "counter_premium",
                modifier = Modifier.widthIn(max = 720.dp)
            )
        }

        item(key = "counter_workshops") {
            SponsorAllocationCounterCard(
                title = "Institutional Workshops",
                subtitle = "Facilitated cohort labs · ₦450,000 / workshop",
                count = uiState.workshopCount,
                subtotalKobo = uiState.workshopSubtotalKobo,
                stepDelta = 1,
                onIncrement = { viewModel.incrementWorkshops(it) },
                onDecrement = { viewModel.incrementWorkshops(-it) },
                tagPrefix = "counter_workshop",
                modifier = Modifier.widthIn(max = 720.dp)
            )
        }

        item(key = "sponsor_cta_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Ready to Formalise This Cohort?",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Generate a structured Memorandum of Understanding (MOU) brief with exact seat counts, Naira/USD budget, and target sector.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = viewModel::openMouFlow,
                        enabled = uiState.totalKobo > 0L,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("request_cohort_mou_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Description,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.sponsor_request_mou))
                    }
                    OutlinedButton(
                        onClick = onOpenSponsorDashboard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("open_sponsor_dashboard_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.BarChart,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open NDPA Cohort Impact Dashboard")
                    }
                }
            }
        }

        item(key = "sponsor_reference_header") {
            SectionHeaderRow(
                title = "Standard Sponsorship Benchmarks",
                countBadge = "5 tiers",
                modifier = Modifier.widthIn(max = 720.dp)
            )
        }

        items(
            items = uiState.sponsorshipTiers,
            key = { "tier_ref_${it.id}" }
        ) { tier ->
            Card(
                onClick = { viewModel.applyPreset(tier) },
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
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = tier.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = tier.allocationSummary,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    PriceDisplayPill(
                        primaryNaira = CurrencyFormatter.formatNairaFromKobo(tier.totalPriceKobo),
                        indicativeUsd = CurrencyFormatter.formatIndicativeUsdFromKobo(tier.totalPriceKobo)
                    )
                }
            }
        }

        item(key = "sponsor_bottom_spacer") {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (uiState.isMouSheetOpen) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = viewModel::dismissMouFlow,
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.sponsor_mou_dialog_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Cohort Allocation: ${uiState.modestCount} MODEST · ${uiState.proCount} PRO · ${uiState.premiumCount} PREMIUM · ${uiState.workshopCount} Workshops",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            text = "Total: ${uiState.formattedNaira} (${uiState.formattedUsd} indicative)",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                OutlinedTextField(
                    value = uiState.mouOrganisationName,
                    onValueChange = viewModel::updateMouOrganisationName,
                    label = { Text("Sponsor / Organisation Name *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mou_org_input")
                )

                OutlinedTextField(
                    value = uiState.mouContactName,
                    onValueChange = viewModel::updateMouContactName,
                    label = { Text("Primary Contact Person *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mou_contact_input")
                )

                OutlinedTextField(
                    value = uiState.mouContactEmail,
                    onValueChange = viewModel::updateMouContactEmail,
                    label = { Text("Official Email Address *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mou_email_input")
                )

                OutlinedTextField(
                    value = uiState.mouTargetSector,
                    onValueChange = viewModel::updateMouTargetSector,
                    label = { Text("Target Region / Sector Focus") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = uiState.mouPreferredQuarter,
                    onValueChange = viewModel::updateMouPreferredQuarter,
                    label = { Text("Preferred Launch Quarter") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = uiState.mouNotes,
                    onValueChange = viewModel::updateMouNotes,
                    label = { Text("Additional Cohort Notes (Optional)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                uiState.mouValidationError?.let { errorMsg ->
                    Text(
                        text = errorMsg,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = viewModel::dismissMouFlow,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = viewModel::submitMouRequest,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mou_submit_button")
                    ) {
                        Text("Generate MOU Brief")
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    uiState.submittedMouDraft?.let { draft ->
        MouDraftSummaryDialog(
            draft = draft,
            onShare = {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(
                        Intent.EXTRA_SUBJECT,
                        "ProClarity Global Cohort MOU Brief — ${draft.organisationName}"
                    )
                    putExtra(Intent.EXTRA_TEXT, buildMouPlainText(draft))
                }
                context.startActivity(
                    Intent.createChooser(shareIntent, "Share Cohort MOU Brief")
                )
            },
            onDismiss = viewModel::dismissSubmittedMouDraft
        )
    }
}

@Composable
private fun SponsorAllocationCounterCard(
    title: String,
    subtitle: String,
    count: Int,
    subtotalKobo: Long,
    stepDelta: Int,
    onIncrement: (Int) -> Unit,
    onDecrement: (Int) -> Unit,
    tagPrefix: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                PriceDisplayPill(
                    primaryNaira = CurrencyFormatter.formatNairaFromKobo(subtotalKobo),
                    indicativeUsd = CurrencyFormatter.formatIndicativeUsdFromKobo(subtotalKobo)
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (stepDelta > 1) {
                        OutlinedButton(
                            onClick = { onDecrement(stepDelta) },
                            enabled = count >= stepDelta,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text("-$stepDelta")
                        }
                    }
                    FilledTonalIconButton(
                        onClick = { onDecrement(1) },
                        enabled = count > 0,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("${tagPrefix}_minus")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Remove,
                            contentDescription = "Decrease $title"
                        )
                    }
                }

                Text(
                    text = count.toString(),
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .widthIn(min = 56.dp)
                        .testTag("${tagPrefix}_value")
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalIconButton(
                        onClick = { onIncrement(1) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("${tagPrefix}_plus")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Increase $title"
                        )
                    }
                    if (stepDelta > 1) {
                        OutlinedButton(
                            onClick = { onIncrement(stepDelta) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text("+$stepDelta")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MouDraftSummaryDialog(
    draft: CohortMouDraft,
    onShare: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("mou_draft_summary_dialog"),
        icon = {
            Icon(
                imageVector = Icons.Filled.AssignmentTurnedIn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = "Cohort MOU Brief Ready",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.testTag("mou_draft_summary_title")
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Prepared for ${draft.organisationName}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                draft.matchedPresetName?.let { preset ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Matched Tier: $preset",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
                Text(
                    text = "Contact: ${draft.contactName} (${draft.contactEmail})",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Sector & Timeline: ${draft.targetRegionOrSector} · ${draft.preferredQuarter}",
                    style = MaterialTheme.typography.bodySmall
                )
                HorizontalDivider()
                Text(
                    text = "MODEST: ${draft.modestCount} · PRO: ${draft.proCount} · PREMIUM: ${draft.premiumCount} · Workshops: ${draft.workshopCount}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "${CurrencyFormatter.formatNairaFromKobo(draft.totalNairaKobo)} (${CurrencyFormatter.formatIndicativeUsdFromKobo(draft.totalNairaKobo)} USD)",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                if (draft.notes.isNotBlank()) {
                    Text(
                        text = "Notes: ${draft.notes}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onShare) {
                Icon(
                    imageVector = Icons.Filled.Share,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.sponsor_mou_share))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}

private fun buildMouPlainText(draft: CohortMouDraft): String = buildString {
    appendLine("PROCLARITY GLOBAL — COHORT SPONSORSHIP MOU BRIEF")
    appendLine("Organisation: ${draft.organisationName}")
    appendLine("Primary Contact: ${draft.contactName} <${draft.contactEmail}>")
    appendLine("Target Sector/Region: ${draft.targetRegionOrSector}")
    appendLine("Preferred Launch: ${draft.preferredQuarter}")
    draft.matchedPresetName?.let { appendLine("Sponsorship Tier Preset: $it") }
    appendLine()
    appendLine("ALLOCATION BREAKDOWN:")
    appendLine("- MODEST (₦75,000): ${draft.modestCount}")
    appendLine("- PRO (₦185,000): ${draft.proCount}")
    appendLine("- PREMIUM (₦425,000): ${draft.premiumCount}")
    appendLine("- Institutional Workshops (₦450,000): ${draft.workshopCount}")
    appendLine()
    appendLine(
        "TOTAL INVESTMENT: ${CurrencyFormatter.formatNairaFromKobo(draft.totalNairaKobo)} " +
            "(Indicative ${CurrencyFormatter.formatIndicativeUsdFromKobo(draft.totalNairaKobo)} USD @ ₦${CurrencyFormatter.NAIRA_PER_USD}/$1)"
    )
    if (draft.notes.isNotBlank()) {
        appendLine()
        appendLine("Notes: ${draft.notes}")
    }
    appendLine()
    appendLine("Unit reference: MODEST ${CurrencyFormatter.formatNairaFromKobo(ProClarityCatalogSeed.MODEST_UNIT_KOBO)} | PRO ${CurrencyFormatter.formatNairaFromKobo(ProClarityCatalogSeed.PRO_UNIT_KOBO)} | PREMIUM ${CurrencyFormatter.formatNairaFromKobo(ProClarityCatalogSeed.PREMIUM_UNIT_KOBO)}")
}
