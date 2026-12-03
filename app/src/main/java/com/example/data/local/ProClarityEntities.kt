package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.CopilotServiceTrack
import com.example.domain.model.DeliverableType
import com.example.domain.model.EmploymentOutcomeStatus
import com.example.domain.model.EngagementStage
import com.example.domain.model.QuestionnaireType
import com.example.domain.model.SyncStatus

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val id: String = DEFAULT_PROFILE_ID,
    val experienceYears: Int,
    val targetRoles: List<String>,
    val targetMarkets: List<String>,
    val cvUri: String?,
    val cvFileName: String?,
    val cvMimeType: String?,
    val cvSizeBytes: Long?,
    val updatedAtEpochMs: Long
) {
    companion object {
        const val DEFAULT_PROFILE_ID = "profile_primary_individual"
    }
}

@Entity(tableName = "engagements")
data class EngagementEntity(
    @PrimaryKey val id: String = DEFAULT_ENGAGEMENT_ID,
    val profileId: String,
    val recommendedTierName: String,
    val stage: EngagementStage,
    val updatedAtEpochMs: Long
) {
    companion object {
        const val DEFAULT_ENGAGEMENT_ID = "engagement_primary_individual"
    }
}

@Entity(tableName = "assessment_sessions")
data class AssessmentSessionEntity(
    @PrimaryKey val id: String,
    val engagementId: String,
    val questionnaireType: QuestionnaireType,
    val answers: Map<String, Int>,
    val totalQuestions: Int,
    val currentQuestionIndex: Int,
    val isSubmitted: Boolean,
    val startedAtEpochMs: Long,
    val updatedAtEpochMs: Long,
    val submittedAtEpochMs: Long?
) {
    companion object {
        fun sessionIdFor(engagementId: String, type: QuestionnaireType): String =
            "${engagementId}_${type.name}"
    }
}

@Entity(tableName = "sync_outbox")
data class SyncOutboxEntity(
    @PrimaryKey val id: String,
    val entityType: String,
    val entityId: String,
    val payloadSummary: String,
    val status: SyncStatus,
    val retryCount: Int,
    val lastError: String?,
    val createdAtEpochMs: Long,
    val syncedAtEpochMs: Long?
)

@Entity(tableName = "deliverables")
data class DeliverableEntity(
    @PrimaryKey val id: String,
    val engagementId: String,
    val title: String,
    val category: DeliverableType,
    val fileName: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val tierName: String,
    val qaApprovedBy: String?,
    val qaApprovedAtEpochMs: Long?,
    val isDownloadedOffline: Boolean,
    val localFilePath: String?,
    val previewSummary: String,
    val updatedAtEpochMs: Long
) {
    val isLockedForQa: Boolean
        get() = qaApprovedBy.isNullOrBlank()
}

@Entity(tableName = "strategy_call_bookings")
data class StrategyCallBookingEntity(
    @PrimaryKey val id: String,
    val engagementId: String,
    val tierName: String,
    val durationMinutes: Int,
    val dateLabel: String,
    val timeSlotLabel: String,
    val practitionerName: String,
    val agendaNotes: String,
    val statusLabel: String,
    val createdAtEpochMs: Long
)

@Entity(tableName = "outcome_surveys")
data class OutcomeSurveyEntity(
    @PrimaryKey val id: String,
    val engagementId: String,
    val day10CsatScore: Int,
    val day10NpsScore: Int,
    val ninetyDayInterviewConversionPercent: Int,
    val sixMonthStatus: EmploymentOutcomeStatus,
    val consentGranted: Boolean,
    val commentary: String,
    val submittedAtEpochMs: Long
)

@Entity(tableName = "practitioner_queue")
data class PractitionerQueueEntity(
    @PrimaryKey val id: String,
    val engagementId: String,
    val clientAlias: String,
    val realFullName: String,
    val email: String,
    val phone: String,
    val currentEmployer: String,
    val statutoryReference: String,
    val track: CopilotServiceTrack,
    val selectedTemplateId: String,
    val targetMarkets: List<String>,
    val targetRoles: List<String>,
    val psychometricSummary: String,
    val cvHighlights: String,
    val sectorComplianceScope: String,
    val slaDeadlineEpochMs: Long,
    val slaLabel: String,
    val linkedDeliverableId: String,
    val deliverableTitle: String,
    val draftContent: String,
    val assembledPromptPayload: String,
    val qaApprovedBy: String?,
    val qaApprovedEpoch: Long?,
    val updatedAtEpochMs: Long
)

@Entity(tableName = "sponsor_cohort_aggregates")
data class SponsorCohortAggregateEntity(
    @PrimaryKey val cohortId: String,
    val cohortName: String,
    val sponsorOrganisation: String,
    val tierMixSummary: String,
    val totalEnrolled: Int,
    val onboardedCount: Int,
    val inProgressCount: Int,
    val completedCount: Int,
    val csatSum: Double,
    val npsPromotersCount: Int,
    val npsPassivesCount: Int,
    val npsDetractorsCount: Int,
    val surveyResponseCount: Int,
    val ninetyDayInterviewConversionAvg: Double,
    val sixMonthPlacementPercent: Double,
    val sixMonthRetentionPercent: Double,
    val femaleCount: Int,
    val maleCount: Int,
    val undisclosedGenderCount: Int,
    val lagosCount: Int,
    val abujaCount: Int,
    val riversCount: Int,
    val ukCount: Int,
    val usCount: Int,
    val uaeCount: Int,
    val employedNewRoleCount: Int,
    val promotedCount: Int,
    val retainedExpandedCount: Int,
    val interviewingCount: Int,
    val updatedAtEpochMs: Long
)

