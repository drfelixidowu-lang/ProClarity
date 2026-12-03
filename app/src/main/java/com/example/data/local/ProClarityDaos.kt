package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.domain.model.EngagementStage
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profiles WHERE id = :id LIMIT 1")
    fun observeProfile(id: String = UserProfileEntity.DEFAULT_PROFILE_ID): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles ORDER BY updatedAtEpochMs DESC")
    fun observeAllProfiles(): Flow<List<UserProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)
}

@Dao
interface EngagementDao {
    @Query("SELECT * FROM engagements WHERE id = :id LIMIT 1")
    fun observeEngagement(id: String = EngagementEntity.DEFAULT_ENGAGEMENT_ID): Flow<EngagementEntity?>

    @Query("SELECT * FROM engagements ORDER BY updatedAtEpochMs DESC")
    fun observeAllEngagements(): Flow<List<EngagementEntity>>

    @Query("SELECT * FROM engagements WHERE id = :id LIMIT 1")
    suspend fun getEngagementOnce(id: String = EngagementEntity.DEFAULT_ENGAGEMENT_ID): EngagementEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEngagement(engagement: EngagementEntity)

    @Query("UPDATE engagements SET stage = :stage, updatedAtEpochMs = :updatedAt WHERE id = :id")
    suspend fun updateStage(id: String, stage: EngagementStage, updatedAt: Long)
}

@Dao
interface AssessmentSessionDao {
    @Query("SELECT * FROM assessment_sessions WHERE id = :id LIMIT 1")
    fun observeSession(id: String): Flow<AssessmentSessionEntity?>

    @Query("SELECT * FROM assessment_sessions WHERE engagementId = :engagementId ORDER BY updatedAtEpochMs DESC")
    fun observeSessionsForEngagement(
        engagementId: String = EngagementEntity.DEFAULT_ENGAGEMENT_ID
    ): Flow<List<AssessmentSessionEntity>>

    @Query("SELECT * FROM assessment_sessions WHERE id = :id LIMIT 1")
    suspend fun getSessionOnce(id: String): AssessmentSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSession(session: AssessmentSessionEntity)
}

@Dao
interface SyncOutboxDao {
    @Query("SELECT * FROM sync_outbox ORDER BY createdAtEpochMs DESC")
    fun observeOutboxItems(): Flow<List<SyncOutboxEntity>>

    @Query("SELECT COUNT(*) FROM sync_outbox WHERE status != 'SYNCED'")
    fun observePendingCount(): Flow<Int>

    @Query("SELECT * FROM sync_outbox WHERE status != 'SYNCED' ORDER BY createdAtEpochMs ASC")
    suspend fun getPendingItemsOnce(): List<SyncOutboxEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOutboxItem(item: SyncOutboxEntity)

    @Query("UPDATE sync_outbox SET status = 'SYNCED', syncedAtEpochMs = :syncedAt, lastError = NULL WHERE id = :id")
    suspend fun markSynced(id: String, syncedAt: Long)

    @Query("UPDATE sync_outbox SET status = 'FAILED', retryCount = retryCount + 1, lastError = :error WHERE id = :id")
    suspend fun markFailed(id: String, error: String)
}

@Dao
interface DeliverableDao {
    @Query("SELECT * FROM deliverables WHERE engagementId = :engagementId ORDER BY (qaApprovedBy IS NULL) ASC, title ASC")
    fun observeDeliverablesForEngagement(
        engagementId: String = EngagementEntity.DEFAULT_ENGAGEMENT_ID
    ): Flow<List<DeliverableEntity>>

    @Query("SELECT * FROM deliverables WHERE id = :id LIMIT 1")
    suspend fun getDeliverableOnce(id: String): DeliverableEntity?

    @Query("SELECT COUNT(*) FROM deliverables")
    suspend fun countDeliverables(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDeliverables(items: List<DeliverableEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDeliverable(item: DeliverableEntity)

    @Query("UPDATE deliverables SET isDownloadedOffline = :downloaded, localFilePath = :localPath, updatedAtEpochMs = :updatedAt WHERE id = :id")
    suspend fun updateOfflineDownloadState(id: String, downloaded: Boolean, localPath: String?, updatedAt: Long)

    @Query("UPDATE deliverables SET qaApprovedBy = :approvedBy, qaApprovedAtEpochMs = :approvedAt, updatedAtEpochMs = :approvedAt WHERE id = :id")
    suspend fun signOffQa(id: String, approvedBy: String, approvedAt: Long)
}

@Dao
interface StrategyCallBookingDao {
    @Query("SELECT * FROM strategy_call_bookings WHERE engagementId = :engagementId ORDER BY createdAtEpochMs DESC")
    fun observeBookingsForEngagement(
        engagementId: String = EngagementEntity.DEFAULT_ENGAGEMENT_ID
    ): Flow<List<StrategyCallBookingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBooking(booking: StrategyCallBookingEntity)
}

@Dao
interface OutcomeSurveyDao {
    @Query("SELECT * FROM outcome_surveys WHERE engagementId = :engagementId ORDER BY submittedAtEpochMs DESC LIMIT 1")
    fun observeLatestSurvey(
        engagementId: String = EngagementEntity.DEFAULT_ENGAGEMENT_ID
    ): Flow<OutcomeSurveyEntity?>

    @Query("SELECT * FROM outcome_surveys ORDER BY submittedAtEpochMs DESC")
    fun observeAllSurveys(): Flow<List<OutcomeSurveyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSurvey(survey: OutcomeSurveyEntity)
}

@Dao
interface PractitionerQueueDao {
    @Query("SELECT * FROM practitioner_queue ORDER BY slaDeadlineEpochMs ASC")
    fun observeQueueSortedBySla(): Flow<List<PractitionerQueueEntity>>

    @Query("SELECT * FROM practitioner_queue WHERE id = :id LIMIT 1")
    suspend fun getQueueItemOnce(id: String): PractitionerQueueEntity?

    @Query("SELECT COUNT(*) FROM practitioner_queue")
    suspend fun countQueueItems(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQueueItems(items: List<PractitionerQueueEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQueueItem(item: PractitionerQueueEntity)

    @Query("UPDATE practitioner_queue SET selectedTemplateId = :templateId, assembledPromptPayload = :promptPayload, updatedAtEpochMs = :updatedAt WHERE id = :id")
    suspend fun updatePromptPayload(id: String, templateId: String, promptPayload: String, updatedAt: Long)

    @Query("UPDATE practitioner_queue SET draftContent = :draftContent, updatedAtEpochMs = :updatedAt WHERE id = :id")
    suspend fun updateDraftContent(id: String, draftContent: String, updatedAt: Long)

    @Query("UPDATE practitioner_queue SET qaApprovedBy = :approvedBy, qaApprovedEpoch = :approvedEpoch, draftContent = :finalDraft, updatedAtEpochMs = :approvedEpoch WHERE id = :id")
    suspend fun markQaSignedOff(id: String, approvedBy: String, approvedEpoch: Long, finalDraft: String)
}

@Dao
interface SponsorCohortAggregateDao {
    @Query("SELECT * FROM sponsor_cohort_aggregates ORDER BY updatedAtEpochMs DESC")
    fun observeCohorts(): Flow<List<SponsorCohortAggregateEntity>>

    @Query("SELECT COUNT(*) FROM sponsor_cohort_aggregates")
    suspend fun countCohorts(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCohorts(items: List<SponsorCohortAggregateEntity>)
}
