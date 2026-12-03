package com.example.data

import com.example.data.local.DeliverableDao
import com.example.data.local.DeliverableEntity
import com.example.data.local.PractitionerQueueDao
import com.example.data.local.PractitionerQueueEntity
import com.example.data.local.ProClarityDatabase
import com.example.data.local.SyncOutboxDao
import com.example.data.local.SyncOutboxEntity
import com.example.data.sync.SyncScheduler
import com.example.domain.copilot.PromptTemplateRegistry
import com.example.domain.model.AssembledPromptPayload
import com.example.domain.model.ClientContextForPrompt
import com.example.domain.model.DeliverableType
import com.example.domain.model.PiiRedactionConfig
import com.example.domain.model.SyncStatus
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class PractitionerCopilotRepository(
    private val queueDao: PractitionerQueueDao,
    private val deliverableDao: DeliverableDao,
    private val syncOutboxDao: SyncOutboxDao,
    private val syncScheduler: SyncScheduler,
    private val clockMs: () -> Long = { System.currentTimeMillis() }
) {
    constructor(
        database: ProClarityDatabase,
        syncScheduler: SyncScheduler,
        clockMs: () -> Long = { System.currentTimeMillis() }
    ) : this(
        queueDao = database.practitionerQueueDao(),
        deliverableDao = database.deliverableDao(),
        syncOutboxDao = database.syncOutboxDao(),
        syncScheduler = syncScheduler,
        clockMs = clockMs
    )

    val queueSortedBySlaFlow: Flow<List<PractitionerQueueEntity>> =
        queueDao.observeQueueSortedBySla()

    suspend fun ensureQueueSeeded() {
        val now = clockMs()
        if (deliverableDao.countDeliverables() == 0) {
            deliverableDao.upsertDeliverables(LifecycleTimelineSeed.seedDeliverables(now))
        }
        if (queueDao.countQueueItems() == 0) {
            queueDao.upsertQueueItems(CopilotAndSponsorSeed.seedPractitionerQueue(now))
        }
    }

    suspend fun assemblePromptPayload(
        queueId: String,
        templateId: String,
        redactionConfig: PiiRedactionConfig
    ): Result<AssembledPromptPayload> {
        val item = queueDao.getQueueItemOnce(queueId)
            ?: return Result.failure(IllegalArgumentException("Queue item not found: $queueId"))

        val context = ClientContextForPrompt(
            clientAlias = item.clientAlias,
            realFullName = item.realFullName,
            email = item.email,
            phone = item.phone,
            currentEmployer = item.currentEmployer,
            statutoryReference = item.statutoryReference,
            targetMarkets = item.targetMarkets,
            targetRoles = item.targetRoles,
            psychometricSummary = item.psychometricSummary,
            cvHighlights = item.cvHighlights,
            sectorComplianceScope = item.sectorComplianceScope
        )

        val payload = PromptTemplateRegistry.assemblePrompt(
            templateId = templateId,
            context = context,
            redactionConfig = redactionConfig
        )

        val combinedPayload = buildString {
            appendLine("=== SYSTEM PROMPT ===")
            appendLine(payload.systemPrompt)
            appendLine()
            appendLine("=== REDACTED CLIENT PAYLOAD ===")
            appendLine(payload.userPayload)
        }

        queueDao.updatePromptPayload(
            id = queueId,
            templateId = templateId,
            promptPayload = combinedPayload,
            updatedAt = clockMs()
        )
        return Result.success(payload)
    }

    suspend fun saveDraftEdit(queueId: String, draftContent: String) {
        queueDao.updateDraftContent(
            id = queueId,
            draftContent = draftContent,
            updatedAt = clockMs()
        )
    }

    /**
     * Populates qaApprovedBy and qaApprovedEpoch on the queue entry and updates/unlocks the
     * matching DeliverableEntity inside the client Deliverable Vault, then queues an outbox sync.
     */
    suspend fun signOffAndReleaseToClientVault(
        queueId: String,
        practitionerName: String,
        finalDraftContent: String
    ): Result<PractitionerQueueEntity> {
        val trimmedPractitioner = practitionerName.trim()
        if (trimmedPractitioner.isBlank()) {
            return Result.failure(IllegalArgumentException("Practitioner name is required to sign off QA."))
        }
        val trimmedDraft = finalDraftContent.trim()
        if (trimmedDraft.isBlank()) {
            return Result.failure(IllegalArgumentException("Draft content cannot be empty before release."))
        }

        val item = queueDao.getQueueItemOnce(queueId)
            ?: return Result.failure(IllegalArgumentException("Queue item not found: $queueId"))

        val approvedEpoch = clockMs()
        queueDao.markQaSignedOff(
            id = item.id,
            approvedBy = trimmedPractitioner,
            approvedEpoch = approvedEpoch,
            finalDraft = trimmedDraft
        )

        val templateSpec = PromptTemplateRegistry.findTemplateById(item.selectedTemplateId)
        val existingDeliverable = deliverableDao.getDeliverableOnce(item.linkedDeliverableId)
        if (existingDeliverable != null) {
            deliverableDao.upsertDeliverable(
                existingDeliverable.copy(
                    qaApprovedBy = trimmedPractitioner,
                    qaApprovedAtEpochMs = approvedEpoch,
                    previewSummary = trimmedDraft.take(360),
                    updatedAtEpochMs = approvedEpoch
                )
            )
        } else {
            val category = templateSpec?.targetDeliverableCategory ?: DeliverableType.PDF_REPORT
            val extension = when (category) {
                DeliverableType.PDF_REPORT -> "pdf"
                DeliverableType.DOCX_CV -> "docx"
                DeliverableType.LINKEDIN_CHECKLIST -> "md"
                DeliverableType.DESIGN_ASSET -> "png"
            }
            val mime = when (category) {
                DeliverableType.PDF_REPORT -> "application/pdf"
                DeliverableType.DOCX_CV -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                DeliverableType.LINKEDIN_CHECKLIST -> "text/markdown"
                DeliverableType.DESIGN_ASSET -> "image/png"
            }
            deliverableDao.upsertDeliverable(
                DeliverableEntity(
                    id = item.linkedDeliverableId,
                    engagementId = item.engagementId,
                    title = item.deliverableTitle,
                    category = category,
                    fileName = "${item.linkedDeliverableId}.$extension",
                    mimeType = mime,
                    fileSizeBytes = (trimmedDraft.toByteArray().size.toLong() + 1024L),
                    tierName = item.track.name,
                    qaApprovedBy = trimmedPractitioner,
                    qaApprovedAtEpochMs = approvedEpoch,
                    isDownloadedOffline = false,
                    localFilePath = null,
                    previewSummary = trimmedDraft.take(360),
                    updatedAtEpochMs = approvedEpoch
                )
            )
        }

        syncOutboxDao.upsertOutboxItem(
            SyncOutboxEntity(
                id = "outbox_QA_${UUID.randomUUID()}",
                entityType = "PRACTITIONER_QA_RELEASE",
                entityId = item.linkedDeliverableId,
                payloadSummary = "approvedBy=$trimmedPractitioner;epoch=$approvedEpoch",
                status = SyncStatus.PENDING,
                retryCount = 0,
                lastError = null,
                createdAtEpochMs = approvedEpoch,
                syncedAtEpochMs = null
            )
        )
        syncScheduler.enqueueSync()

        val updated = queueDao.getQueueItemOnce(item.id) ?: item.copy(
            qaApprovedBy = trimmedPractitioner,
            qaApprovedEpoch = approvedEpoch,
            draftContent = trimmedDraft,
            updatedAtEpochMs = approvedEpoch
        )
        return Result.success(updated)
    }
}
