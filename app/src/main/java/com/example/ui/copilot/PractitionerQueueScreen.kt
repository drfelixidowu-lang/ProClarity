package com.example.ui.copilot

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.example.data.local.PractitionerQueueEntity
import com.example.domain.model.CopilotServiceTrack
import com.example.ui.components.SectionHeaderRow
import com.example.ui.theme.JetBrainsMonoFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PractitionerQueueScreen(
    viewModel: PractitionerQueueViewModel,
    onOpenClientVault: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedItem = uiState.selectedItem

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("practitioner_queue_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item(key = "copilot_header") {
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
                            text = "Practitioner Copilot",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Icon(
                            imageVector = Icons.Filled.GppGood,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Text(
                        text = "SLA-prioritised engagement queue with zero-hallucination prompt builders, PII redaction controls, draft review editor, and Vault QA release.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.86f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "${uiState.pendingCount} Pending QA",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "${uiState.signedOffCount} Vault Released",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        item(key = "copilot_track_filters") {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "track_all") {
                    FilterChip(
                        selected = uiState.selectedTrackFilter == null,
                        onClick = { viewModel.selectTrackFilter(null) },
                        label = { Text("All Tracks") }
                    )
                }
                items(
                    items = CopilotServiceTrack.entries,
                    key = { it.name }
                ) { track ->
                    FilterChip(
                        selected = uiState.selectedTrackFilter == track,
                        onClick = { viewModel.selectTrackFilter(track) },
                        label = { Text(track.name) },
                        modifier = Modifier.testTag("copilot_track_${track.name}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
        }

        item(key = "copilot_queue_header") {
            SectionHeaderRow(
                title = "SLA-Ordered Engagement Queue",
                countBadge = "${uiState.visibleQueueItems.size} active",
                modifier = Modifier.widthIn(max = 720.dp)
            )
        }

        items(
            items = uiState.visibleQueueItems,
            key = { it.id }
        ) { item ->
            QueueEngagementCard(
                item = item,
                selected = item.id == uiState.selectedQueueId,
                onClick = { viewModel.selectQueueItem(item.id) },
                modifier = Modifier.widthIn(max = 720.dp)
            )
        }

        if (selectedItem != null) {
            item(key = "copilot_workbench_templates_${selectedItem.id}") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .testTag("copilot_workbench_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SectionHeaderRow(
                            title = "Prompt Assembly · ${selectedItem.clientAlias}",
                            countBadge = selectedItem.track.name
                        )

                        Text(
                            text = "1. Select Structured Prompt Template",
                            style = MaterialTheme.typography.titleSmall
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(
                                items = uiState.availableTemplatesForSelected,
                                key = { it.id }
                            ) { spec ->
                                FilterChip(
                                    selected = spec.id == uiState.selectedTemplateId,
                                    onClick = { viewModel.selectTemplate(spec.id) },
                                    label = { Text(spec.title) },
                                    modifier = Modifier.testTag("template_chip_${spec.id}"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                                    )
                                )
                            }
                        }

                        val activeTemplate = uiState.availableTemplatesForSelected
                            .firstOrNull { it.id == uiState.selectedTemplateId }
                        activeTemplate?.let { spec ->
                            Text(
                                text = "${spec.scopeSummary} (${spec.outputFormat})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (spec.requiresLicensedLegalOrTaxSignOff) {
                                Surface(
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("copilot_statutory_warning")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Warning,
                                            contentDescription = "Statutory Sign-off Required",
                                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "Statutory filings require licensed legal/tax sign-off prior to CAC, NRS 2026, NSITF, PENCOM, ITF, or NDPC submission.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "copilot_redaction_toggles_${selectedItem.id}") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "2. PII Redaction Toggles",
                            style = MaterialTheme.typography.titleSmall
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = uiState.redactionConfig.redactFullName,
                                onClick = { viewModel.toggleRedactFullName(!uiState.redactionConfig.redactFullName) },
                                label = { Text("Redact Full Name") },
                                modifier = Modifier.testTag("redact_name_toggle")
                            )
                            FilterChip(
                                selected = uiState.redactionConfig.redactContactDetails,
                                onClick = { viewModel.toggleRedactContactDetails(!uiState.redactionConfig.redactContactDetails) },
                                label = { Text("Redact Email/Phone") },
                                modifier = Modifier.testTag("redact_contact_toggle")
                            )
                            FilterChip(
                                selected = uiState.redactionConfig.redactCurrentEmployer,
                                onClick = { viewModel.toggleRedactEmployer(!uiState.redactionConfig.redactCurrentEmployer) },
                                label = { Text("Redact Employer") },
                                modifier = Modifier.testTag("redact_employer_toggle")
                            )
                            FilterChip(
                                selected = uiState.redactionConfig.redactStatutoryIds,
                                onClick = { viewModel.toggleRedactStatutoryIds(!uiState.redactionConfig.redactStatutoryIds) },
                                label = { Text("Redact RC/NIN/TIN") },
                                modifier = Modifier.testTag("redact_statutory_toggle")
                            )
                        }
                    }
                }
            }

            item(key = "copilot_assemble_cta_${selectedItem.id}") {
                Button(
                    onClick = viewModel::assembleOneTapPrompt,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("copilot_assemble_prompt_button")
                ) {
                    Icon(Icons.Filled.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Assemble Zero-Hallucination Prompt Payload")
                }
            }

            uiState.assembledPrompt?.let { assembled ->
                item(key = "copilot_assembled_payload_${selectedItem.id}") {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 720.dp)
                            .testTag("copilot_assembled_payload_box")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Redaction Guard: ${assembled.redactionAuditTags.joinToString(", ").ifEmpty { "NONE" }}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = assembled.systemPrompt + "\n\n" + assembled.userPayload,
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            item(key = "copilot_draft_editor_card_${selectedItem.id}") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "3. Draft Review Editor",
                            style = MaterialTheme.typography.titleSmall
                        )
                        OutlinedTextField(
                            value = uiState.draftEditorText,
                            onValueChange = viewModel::updateDraftText,
                            label = { Text("Deliverable Draft (${selectedItem.deliverableTitle})") },
                            minLines = 3,
                            maxLines = 5,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("copilot_draft_editor")
                        )

                        OutlinedTextField(
                            value = uiState.practitionerSignerName,
                            onValueChange = viewModel::updatePractitionerSigner,
                            label = { Text("Signing Practitioner Name & Credentials *") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("copilot_signer_input")
                        )
                    }
                }
            }

            item(key = "copilot_signoff_actions_${selectedItem.id}") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        uiState.errorMessage?.let { err ->
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.testTag("copilot_error_text")
                            )
                        }

                        uiState.statusMessage?.let { msg ->
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("copilot_status_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = msg,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = viewModel::saveDraftEdit,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("copilot_save_draft_button")
                            ) {
                                Text("Save Draft")
                            }
                            OutlinedButton(
                                onClick = onOpenClientVault,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("copilot_open_vault_button")
                            ) {
                                Text("Open Vault")
                            }
                        }
                    }
                }
            }

            item(key = "copilot_signoff_release_cta_${selectedItem.id}") {
                Button(
                    onClick = viewModel::signOffAndReleaseToVault,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("copilot_signoff_release_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign Off & Release to Client Vault")
                }
            }
        }

        item(key = "copilot_bottom_spacer") {
            Spacer(
                modifier = Modifier
                    .height(48.dp)
                    .testTag("copilot_bottom_spacer")
            )
        }
    }
}

@Composable
private fun QueueEngagementCard(
    item: PractitionerQueueEntity,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isSignedOff = !item.qaApprovedBy.isNullOrBlank()

    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("queue_card_${item.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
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
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${item.clientAlias} · ${item.track.name}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    color = if (isSignedOff) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.tertiaryContainer
                    },
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isSignedOff) Icons.Filled.CheckCircle else Icons.Filled.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = if (isSignedOff) "QA Released" else item.slaLabel,
                            fontFamily = JetBrainsMonoFamily,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
            Text(
                text = item.deliverableTitle,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "Markets: ${item.targetMarkets.joinToString("/")} · Roles: ${item.targetRoles.joinToString(", ")}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (isSignedOff) {
                Text(
                    text = "Approved by ${item.qaApprovedBy} @ ${item.qaApprovedEpoch}",
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.testTag("queue_approved_label_${item.id}")
                )
            }
        }
    }
}
