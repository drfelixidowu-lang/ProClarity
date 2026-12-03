package com.example.data

import com.example.data.local.ProClarityDatabase
import com.example.data.local.SponsorCohortAggregateDao
import com.example.data.local.SponsorCohortAggregateEntity
import com.example.domain.model.DemographicSlice
import com.example.domain.model.LocationSlice
import com.example.domain.model.PlacementIndicatorSlice
import com.example.domain.model.SponsorCohortSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.math.roundToInt

/**
 * NDPA-compliant Sponsor Dashboard Repository.
 *
 * PRIVACY BOUNDARY BY CONSTRUCTION:
 * This repository only has access to SponsorCohortAggregateDao and NEVER imports or queries
 * UserProfileDao, AssessmentSessionDao, DeliverableDao, or PractitionerQueueDao.
 * Individual names, emails, CVs, and individual psychometric scores can never be returned
 * to Sponsor accounts.
 */
class SponsorDashboardRepository(
    private val cohortAggregateDao: SponsorCohortAggregateDao,
    private val clockMs: () -> Long = { System.currentTimeMillis() }
) {
    constructor(
        database: ProClarityDatabase,
        clockMs: () -> Long = { System.currentTimeMillis() }
    ) : this(
        cohortAggregateDao = database.sponsorCohortAggregateDao(),
        clockMs = clockMs
    )

    val cohortSummariesFlow: Flow<List<SponsorCohortSummary>> =
        cohortAggregateDao.observeCohorts().map { entities ->
            entities.map(::toNdpaAggregateSummary)
        }

    suspend fun ensureCohortsSeeded() {
        if (cohortAggregateDao.countCohorts() == 0) {
            cohortAggregateDao.upsertCohorts(CopilotAndSponsorSeed.seedSponsorCohorts(clockMs()))
        }
    }

    private fun toNdpaAggregateSummary(entity: SponsorCohortAggregateEntity): SponsorCohortSummary {
        val enrolled = entity.totalEnrolled.coerceAtLeast(1)
        val surveyCount = entity.surveyResponseCount.coerceAtLeast(1)
        val completionPct = (entity.completedCount * 100f) / enrolled

        val csatAvg = ((entity.csatSum / surveyCount) * 10.0).roundToInt() / 10.0
        val npsScore = (((entity.npsPromotersCount - entity.npsDetractorsCount) * 100.0) / surveyCount)
            .roundToInt()

        val genderTotal = (entity.femaleCount + entity.maleCount + entity.undisclosedGenderCount).coerceAtLeast(1)
        val genderBreakdown = listOf(
            DemographicSlice(
                label = "Female",
                count = suppressSmallCell(entity.femaleCount),
                percentage = (entity.femaleCount * 100f) / genderTotal
            ),
            DemographicSlice(
                label = "Male",
                count = suppressSmallCell(entity.maleCount),
                percentage = (entity.maleCount * 100f) / genderTotal
            ),
            DemographicSlice(
                label = "Undisclosed / Other",
                count = suppressSmallCell(entity.undisclosedGenderCount),
                percentage = (entity.undisclosedGenderCount * 100f) / genderTotal
            )
        )

        val locTotal = (
            entity.lagosCount + entity.abujaCount + entity.riversCount +
                entity.ukCount + entity.usCount + entity.uaeCount
            ).coerceAtLeast(1)

        val locationBreakdown = listOf(
            LocationSlice("Lagos State", "NG", suppressSmallCell(entity.lagosCount), (entity.lagosCount * 100f) / locTotal),
            LocationSlice("Abuja FCT", "NG", suppressSmallCell(entity.abujaCount), (entity.abujaCount * 100f) / locTotal),
            LocationSlice("Rivers State", "NG", suppressSmallCell(entity.riversCount), (entity.riversCount * 100f) / locTotal),
            LocationSlice("United Kingdom", "UK", suppressSmallCell(entity.ukCount), (entity.ukCount * 100f) / locTotal),
            LocationSlice("United States", "US", suppressSmallCell(entity.usCount), (entity.usCount * 100f) / locTotal),
            LocationSlice("United Arab Emirates", "AE", suppressSmallCell(entity.uaeCount), (entity.uaeCount * 100f) / locTotal)
        )

        val outcomeTotal = (
            entity.employedNewRoleCount + entity.promotedCount +
                entity.retainedExpandedCount + entity.interviewingCount
            ).coerceAtLeast(1)

        val placementIndicators = listOf(
            PlacementIndicatorSlice(
                outcomeLabel = "Employed — New Role",
                count = suppressSmallCell(entity.employedNewRoleCount),
                percentage = (entity.employedNewRoleCount * 100f) / outcomeTotal
            ),
            PlacementIndicatorSlice(
                outcomeLabel = "Promoted Internally",
                count = suppressSmallCell(entity.promotedCount),
                percentage = (entity.promotedCount * 100f) / outcomeTotal
            ),
            PlacementIndicatorSlice(
                outcomeLabel = "Retained & Expanded Scope",
                count = suppressSmallCell(entity.retainedExpandedCount),
                percentage = (entity.retainedExpandedCount * 100f) / outcomeTotal
            ),
            PlacementIndicatorSlice(
                outcomeLabel = "Actively Interviewing (90d+)",
                count = suppressSmallCell(entity.interviewingCount),
                percentage = (entity.interviewingCount * 100f) / outcomeTotal
            )
        )

        return SponsorCohortSummary(
            cohortId = entity.cohortId,
            cohortName = entity.cohortName,
            sponsorOrganisation = entity.sponsorOrganisation,
            tierMixSummary = entity.tierMixSummary,
            totalEnrolled = entity.totalEnrolled,
            onboardedCount = entity.onboardedCount,
            inProgressCount = entity.inProgressCount,
            completedCount = entity.completedCount,
            averageCompletionPercent = completionPct,
            genderBreakdown = genderBreakdown,
            locationBreakdown = locationBreakdown,
            csatAverage = csatAvg,
            npsScore = npsScore,
            surveyResponseCount = entity.surveyResponseCount,
            ninetyDayConversionPercent = entity.ninetyDayInterviewConversionAvg,
            sixMonthPlacementPercent = entity.sixMonthPlacementPercent,
            sixMonthRetentionPercent = entity.sixMonthRetentionPercent,
            placementIndicators = placementIndicators,
            ndpaComplianceStatement = "NDPA Data Minimisation Enforced: Aggregate cohort telemetry only. Individual names, CVs, and psychometric profiles are structurally withheld from Sponsor accounts."
        )
    }

    /**
     * NDPA k-anonymity small-cell guard: cells with 1 or 2 individuals are suppressed to 0
     * count in raw display to prevent re-identification in small regional slices.
     */
    private fun suppressSmallCell(count: Int): Int = if (count in 1 until 3) 0 else count
}
