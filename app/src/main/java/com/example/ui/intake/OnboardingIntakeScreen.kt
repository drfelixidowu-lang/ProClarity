package com.example.ui.intake

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.PsychometricQuestionBank
import com.example.domain.model.EngagementStage
import com.example.domain.model.TargetMarket
import com.example.ui.components.SectionHeaderRow

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingIntakeScreen(
    viewModel: OnboardingIntakeViewModel,
    onStartAssessment: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val openCvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        viewModel.handleDocumentPicked(uri, context.contentResolver)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("onboarding_intake_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item(key = "intake_header_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .testTag("intake_header_card"),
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
                            text = "Individual Onboarding",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(50),
                            onClick = viewModel::triggerSyncNow
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (uiState.pendingSyncCount > 0) {
                                        Icons.Filled.CloudQueue
                                    } else {
                                        Icons.Filled.CloudDone
                                    },
                                    contentDescription = "Offline sync status",
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (uiState.pendingSyncCount > 0) {
                                        "${uiState.pendingSyncCount} queued"
                                    } else {
                                        "Synced"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.testTag("intake_sync_badge")
                                )
                            }
                        }
                    }

                    Text(
                        text = "Calibrate experience, target roles, global corridors, and attach your current CV. Saved locally with offline sync.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                    )

                    EngagementStageBanner(stage = uiState.engagementStage)
                }
            }
        }

        item(key = "intake_experience_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeaderRow(
                        title = "1. Experience Years",
                        countBadge = uiState.alignedTierLabel
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledTonalIconButton(
                            onClick = { viewModel.adjustExperienceYears(-1) },
                            enabled = uiState.parsedExperienceYears > 0,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("intake_exp_minus")
                        ) {
                            Icon(Icons.Filled.Remove, contentDescription = "Decrease years")
                        }
                        OutlinedTextField(
                            value = uiState.experienceYearsInput,
                            onValueChange = viewModel::updateExperienceYearsInput,
                            label = { Text("Years of Experience") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("intake_exp_input")
                        )
                        FilledTonalIconButton(
                            onClick = { viewModel.adjustExperienceYears(1) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("intake_exp_plus")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Increase years")
                        }
                    }
                }
            }
        }

        item(key = "intake_roles_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeaderRow(
                        title = "2. Target Roles",
                        countBadge = "${uiState.targetRoles.size} added"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = uiState.roleInput,
                            onValueChange = viewModel::updateRoleInput,
                            label = { Text("Add target role (e.g. Head of Risk)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { viewModel.addTargetRole() }),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("intake_role_input")
                        )
                        Button(
                            onClick = { viewModel.addTargetRole() },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("intake_add_role_button")
                        ) {
                            Text("Add")
                        }
                    }

                    if (uiState.targetRoles.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            uiState.targetRoles.forEach { role ->
                                InputChip(
                                    selected = true,
                                    onClick = { viewModel.removeTargetRole(role) },
                                    label = { Text(role) },
                                    trailingIcon = {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "Remove $role",
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                )
                            }
                        }
                    }

                    Text(
                        text = "Quick suggestions",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PsychometricQuestionBank.suggestedRoles
                            .filterNot { it in uiState.targetRoles }
                            .forEach { suggestion ->
                                AssistChip(
                                    onClick = { viewModel.addTargetRole(suggestion) },
                                    label = { Text("+ $suggestion") },
                                    modifier = Modifier.testTag("role_suggestion_${suggestion.replace(" ", "_")}")
                                )
                            }
                    }
                }
            }
        }

        item(key = "intake_markets_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeaderRow(
                        title = "3. Target Markets",
                        countBadge = uiState.selectedMarkets.joinToString(", ") { it.code }.ifEmpty { "None" }
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TargetMarket.entries.forEach { market ->
                            val selected = market in uiState.selectedMarkets
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.toggleMarket(market) },
                                label = { Text(market.displayName) },
                                modifier = Modifier.testTag("market_chip_${market.code}"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                                )
                            )
                        }
                    }
                }
            }
        }

        item(key = "intake_cv_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeaderRow(
                        title = "4. Existing CV Attachment",
                        countBadge = "PDF / DOCX · ≤15 MB"
                    )
                    uiState.cvAttachment?.let { cv ->
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cv_attached_card")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Description,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                    Column {
                                        Text(
                                            text = cv.fileName,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "${cv.sizeFormatted} · ${if (cv.mimeType == "application/pdf") "PDF" else "DOCX"}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = viewModel::clearCvAttachment,
                                    modifier = Modifier.testTag("cv_remove_button")
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = "Remove CV")
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            openCvLauncher.launch(CvDocumentValidator.OPEN_DOCUMENT_MIME_ARRAY)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("attach_cv_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AttachFile,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (uiState.cvAttachment == null) "Attach CV (PDF or DOCX, max 15 MB)" else "Replace CV Document")
                    }

                    uiState.cvErrorMessage?.let { error ->
                        Text(
                            text = error,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.testTag("cv_error_text")
                        )
                    }
                }
            }
        }

        item(key = "intake_actions_card") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                uiState.formValidationError?.let { error ->
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = error,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier
                                .padding(12.dp)
                                .testTag("intake_validation_error")
                        )
                    }
                }

                uiState.lastSavedMessage?.let { msg ->
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.testTag("intake_saved_banner")
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.saveIntake(advanceToAssessment = false) },
                        enabled = !uiState.isSaving,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("intake_save_button")
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Draft")
                    }
                    Button(
                        onClick = {
                            viewModel.saveIntake(
                                advanceToAssessment = true,
                                onSavedAndAdvance = onStartAssessment
                            )
                        },
                        enabled = !uiState.isSaving,
                        modifier = Modifier
                            .weight(1.3f)
                            .minimumInteractiveComponentSize()
                            .testTag("intake_proceed_assess_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary
                        )
                    ) {
                        Text("Start Assessment")
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        item(key = "intake_bottom_spacer") {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun EngagementStageBanner(
    stage: EngagementStage,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("engagement_stage_banner"),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        EngagementStage.entries.forEach { step ->
            val reached = step.stepOrder <= stage.stepOrder
            val active = step == stage
            Surface(
                modifier = Modifier.weight(1f),
                color = when {
                    active -> MaterialTheme.colorScheme.tertiary
                    reached -> MaterialTheme.colorScheme.secondary
                    else -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.14f)
                },
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "${step.stepOrder}. ${step.label.uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    color = when {
                        active -> MaterialTheme.colorScheme.onTertiary
                        reached -> MaterialTheme.colorScheme.onSecondary
                        else -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.72f)
                    },
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
        }
    }
}
