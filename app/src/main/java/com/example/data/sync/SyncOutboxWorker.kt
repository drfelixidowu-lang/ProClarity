package com.example.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.data.local.ProClarityDatabase
import com.example.data.local.SyncOutboxDao
import com.example.data.local.SyncOutboxEntity

interface OutboxSyncGateway {
    suspend fun pushOutboxItem(item: SyncOutboxEntity): Result<Unit>
}

class DefaultOutboxSyncGateway : OutboxSyncGateway {
    override suspend fun pushOutboxItem(item: SyncOutboxEntity): Result<Unit> {
        return if (item.entityId.isBlank() || item.payloadSummary.isBlank()) {
            Result.failure(IllegalArgumentException("Invalid outbox payload for ${item.id}"))
        } else {
            Result.success(Unit)
        }
    }
}

class SyncOutboxProcessor(
    private val outboxDao: SyncOutboxDao,
    private val gateway: OutboxSyncGateway = DefaultOutboxSyncGateway(),
    private val clockMs: () -> Long = { System.currentTimeMillis() }
) {
    suspend fun processPending(): ListenableWorkerResult {
        val pending = outboxDao.getPendingItemsOnce()
        if (pending.isEmpty()) {
            return ListenableWorkerResult.Success(syncedCount = 0)
        }

        var synced = 0
        var hasTransientFailure = false

        for (item in pending) {
            val pushResult = gateway.pushOutboxItem(item)
            if (pushResult.isSuccess) {
                outboxDao.markSynced(item.id, clockMs())
                synced++
            } else {
                val err = pushResult.exceptionOrNull()?.message ?: "Sync error"
                outboxDao.markFailed(item.id, err)
                hasTransientFailure = true
            }
        }

        return if (hasTransientFailure) {
            ListenableWorkerResult.Retry(syncedCount = synced)
        } else {
            ListenableWorkerResult.Success(syncedCount = synced)
        }
    }

    sealed class ListenableWorkerResult {
        data class Success(val syncedCount: Int) : ListenableWorkerResult()
        data class Retry(val syncedCount: Int) : ListenableWorkerResult()
    }
}

class SyncOutboxWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val db = databaseOverride ?: ProClarityDatabase.getInstance(applicationContext)
        val gateway = gatewayOverride ?: DefaultOutboxSyncGateway()
        val processor = SyncOutboxProcessor(db.syncOutboxDao(), gateway)

        return when (processor.processPending()) {
            is SyncOutboxProcessor.ListenableWorkerResult.Success -> Result.success()
            is SyncOutboxProcessor.ListenableWorkerResult.Retry -> Result.retry()
        }
    }

    companion object {
        @Volatile
        var databaseOverride: ProClarityDatabase? = null

        @Volatile
        var gatewayOverride: OutboxSyncGateway? = null
    }
}
