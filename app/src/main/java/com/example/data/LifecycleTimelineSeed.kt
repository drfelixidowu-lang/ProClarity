package com.example.data

import com.example.data.local.DeliverableEntity
import com.example.data.local.EngagementEntity
import com.example.domain.model.DeliverableType
import com.example.domain.model.EngagementMilestone
import com.example.domain.model.EngagementStage
import com.example.domain.model.MilestoneStatus

object LifecycleTimelineSeed {

    fun buildIndividualMilestones(
        currentStage: EngagementStage,
        hasBooking: Boolean,
        hasApprovedDeliverables: Boolean,
        hasSurvey: Boolean
    ): List<EngagementMilestone> {
        val activeIndex = when {
            hasSurvey -> 8
            hasBooking && currentStage == EngagementStage.ANALYSE -> 6
            currentStage == EngagementStage.ANALYSE -> 4
            currentStage == EngagementStage.ASSESS -> 2
            else -> 1
        }

        fun statusFor(step: Int): MilestoneStatus = when {
            hasSurvey && step <= 8 -> MilestoneStatus.COMPLETED
            step < activeIndex -> MilestoneStatus.COMPLETED
            step == activeIndex -> MilestoneStatus.IN_PROGRESS
            else -> MilestoneStatus.UPCOMING
        }

        fun slaLabel(step: Int, defaultWindow: String): String = when (statusFor(step)) {
            MilestoneStatus.COMPLETED -> "SLA Met"
            MilestoneStatus.IN_PROGRESS -> "Active · $defaultWindow"
            MilestoneStatus.UPCOMING -> "Window · $defaultWindow"
        }

        return listOf(
            EngagementMilestone(
                id = "ind_1_onboard",
                stepNumber = 1,
                code = "ONBOARD",
                title = "Profile & CV Intake",
                description = "Capture experience years, target roles, global corridors (NG/UK/US/AE), and existing CV upload.",
                slaWindow = "Day 1 (24h)",
                slaCountdownLabel = slaLabel(1, "24h remaining"),
                status = statusFor(1)
            ),
            EngagementMilestone(
                id = "ind_2_assess",
                stepNumber = 2,
                code = "ASSESS",
                title = "Psychometric Assessment",
                description = "Complete DISC Brief, DISC + Big Five, or Hogan 360° behavioural battery offline or online.",
                slaWindow = "Days 1–2 (48h)",
                slaCountdownLabel = slaLabel(2, "36h remaining"),
                status = statusFor(2)
            ),
            EngagementMilestone(
                id = "ind_3_analyse",
                stepNumber = 3,
                code = "ANALYSE",
                title = "Behavioural Synthesis",
                description = "Psychologist & strategist cross-map psychometric traits against target market competency benchmarks.",
                slaWindow = "Days 2–4 (48h)",
                slaCountdownLabel = slaLabel(3, "48h SLA"),
                status = statusFor(3)
            ),
            EngagementMilestone(
                id = "ind_4_draft",
                stepNumber = 4,
                code = "DRAFT",
                title = "Asset Crafting & Drafting",
                description = "Produce ATS/Executive CV, LinkedIn optimisation pack, Career Alignment Memo/Report, and Dossier.",
                slaWindow = "Days 4–6 (48h)",
                slaCountdownLabel = slaLabel(4, "48h SLA"),
                status = statusFor(4)
            ),
            EngagementMilestone(
                id = "ind_5_qa",
                stepNumber = 5,
                code = "QA_REVIEW",
                title = "Practitioner Quality Review",
                description = "Senior practitioner audits psychometric fidelity, ATS parsing, and formatting prior to vault sign-off.",
                slaWindow = "Days 6–7 (24h)",
                slaCountdownLabel = if (hasApprovedDeliverables) "Signed Off" else slaLabel(5, "24h SLA"),
                status = statusFor(5)
            ),
            EngagementMilestone(
                id = "ind_6_call",
                stepNumber = 6,
                code = "CALL_BOOKING",
                title = "Strategy Debrief Call",
                description = "30-, 60-, or 120-minute tier-aligned advisory session walking through insights and positioning.",
                slaWindow = "Days 7–8 (24h)",
                slaCountdownLabel = if (hasBooking) "Slot Booked" else slaLabel(6, "Book slot"),
                status = statusFor(6)
            ),
            EngagementMilestone(
                id = "ind_7_deliver",
                stepNumber = 7,
                code = "DELIVER",
                title = "Secure Vault Handover",
                description = "QA-signed PDFs, DOCX CVs, LinkedIn checklists, and design banners unlock for authenticated offline download.",
                slaWindow = "Days 8–10 (48h)",
                slaCountdownLabel = slaLabel(7, "Days 8–10"),
                status = statusFor(7)
            ),
            EngagementMilestone(
                id = "ind_8_followup",
                stepNumber = 8,
                code = "FOLLOW_UP",
                title = "Outcome Follow-Up Loop",
                description = "Day-10 CSAT/NPS pulse, 90-day interview conversion check, and 6-month placement/promotion tracking.",
                slaWindow = "Day 10 / 90d / 6m",
                slaCountdownLabel = if (hasSurvey) "Survey Logged" else slaLabel(8, "Day 10 Gate"),
                status = statusFor(8)
            )
        )
    }

    fun buildOrganisationalMilestones(activeStep: Int = 2): List<EngagementMilestone> {
        fun statusFor(step: Int): MilestoneStatus = when {
            step < activeStep -> MilestoneStatus.COMPLETED
            step == activeStep -> MilestoneStatus.IN_PROGRESS
            else -> MilestoneStatus.UPCOMING
        }

        fun sla(step: Int, window: String): String = when (statusFor(step)) {
            MilestoneStatus.COMPLETED -> "SLA Met"
            MilestoneStatus.IN_PROGRESS -> "Active · $window"
            MilestoneStatus.UPCOMING -> "Window · $window"
        }

        return listOf(
            EngagementMilestone(
                id = "org_1_discovery",
                stepNumber = 1,
                code = "DISCOVERY",
                title = "Statutory & Scope Discovery",
                description = "Kick-off scoping across CAC, NRS 2026 RC/NIN TIN alignment, NSITF, PENCOM, ITF, and NDPC baselines.",
                slaWindow = "Days 1–3",
                slaCountdownLabel = sla(1, "72h window"),
                status = statusFor(1)
            ),
            EngagementMilestone(
                id = "org_2_diagnostic",
                stepNumber = 2,
                code = "DIAGNOSTIC",
                title = "Workforce & Compliance Audit",
                description = "Psychometric team profiling, HR policy gap analysis, and regulatory documentation verification.",
                slaWindow = "Days 4–7",
                slaCountdownLabel = sla(2, "72h remaining"),
                status = statusFor(2)
            ),
            EngagementMilestone(
                id = "org_3_design",
                stepNumber = 3,
                code = "DESIGN",
                title = "Policy, EVP & L&D Architecture",
                description = "Draft compliant employee handbooks, KPI structures, EVP scorecards, and tailored workshop curricula.",
                slaWindow = "Days 8–12",
                slaCountdownLabel = sla(3, "5 business days"),
                status = statusFor(3)
            ),
            EngagementMilestone(
                id = "org_4_validation",
                stepNumber = 4,
                code = "VALIDATION",
                title = "Executive & Legal Sign-Off",
                description = "Board/CHRO walkthrough of draft policies, psychometric talent maps, and statutory filing packs.",
                slaWindow = "Days 13–15",
                slaCountdownLabel = sla(4, "72h review"),
                status = statusFor(4)
            ),
            EngagementMilestone(
                id = "org_5_deployment",
                stepNumber = 5,
                code = "DEPLOYMENT",
                title = "Workshops, Filings & Coaching",
                description = "Execute L&D sessions, submit regulatory registrations, and run 1-on-1 executive leadership sessions.",
                slaWindow = "Days 16–22",
                slaCountdownLabel = sla(5, "7 business days"),
                status = statusFor(5)
            ),
            EngagementMilestone(
                id = "org_6_handover",
                stepNumber = 6,
                code = "HANDOVER",
                title = "Vault & People Analytics Transfer",
                description = "Deliver signed governance packs, talent dashboards, and UK/US/UAE expansion readiness briefs.",
                slaWindow = "Days 23–26",
                slaCountdownLabel = sla(6, "4 business days"),
                status = statusFor(6)
            ),
            EngagementMilestone(
                id = "org_7_audit",
                stepNumber = 7,
                code = "OUTCOME_AUDIT",
                title = "30/90/180-Day Impact Audit",
                description = "Track retention, hiring conversion, statutory audit pass rate, and cohort capability ROI.",
                slaWindow = "Days 30–180",
                slaCountdownLabel = sla(7, "90d & 6m check"),
                status = statusFor(7)
            )
        )
    }

    fun seedDeliverables(now: Long = System.currentTimeMillis()): List<DeliverableEntity> = listOf(
        DeliverableEntity(
            id = "deliv_psychometric_pdf",
            engagementId = EngagementEntity.DEFAULT_ENGAGEMENT_ID,
            title = "DISC + Big Five 12-Page Psychometric Report",
            category = DeliverableType.PDF_REPORT,
            fileName = "ProClarity_DISC_Big5_Report.pdf",
            mimeType = "application/pdf",
            fileSizeBytes = 1_420_500L,
            tierName = "PRO",
            qaApprovedBy = "Dr. Chidi Nwosu (Lead Psychologist)",
            qaApprovedAtEpochMs = now - 3_600_000L,
            isDownloadedOffline = false,
            localFilePath = null,
            previewSummary = "12-page behavioural synthesis covering Dominance/Influence balance, Big Five Openness (88th percentile), leadership blind spots, and interview narrative anchors.",
            updatedAtEpochMs = now - 3_600_000L
        ),
        DeliverableEntity(
            id = "deliv_ats_cv_docx",
            engagementId = EngagementEntity.DEFAULT_ENGAGEMENT_ID,
            title = "ATS CV ReVAMP (Editable Word)",
            category = DeliverableType.DOCX_CV,
            fileName = "ProClarity_ATS_CV_ReVAMP.docx",
            mimeType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            fileSizeBytes = 385_200L,
            tierName = "PRO",
            qaApprovedBy = "Amaka Eze (Senior Career Strategist)",
            qaApprovedAtEpochMs = now - 2_400_000L,
            isDownloadedOffline = false,
            localFilePath = null,
            previewSummary = "Keyword-calibrated ATS-compliant CV structured with quantified commercial metrics, cross-border NG/UK compliance leadership bullets, and executive summary.",
            updatedAtEpochMs = now - 2_400_000L
        ),
        DeliverableEntity(
            id = "deliv_linkedin_checklist",
            engagementId = EngagementEntity.DEFAULT_ENGAGEMENT_ID,
            title = "LinkedIn Authority & Optimisation Checklist",
            category = DeliverableType.LINKEDIN_CHECKLIST,
            fileName = "ProClarity_LinkedIn_Checklist.md",
            mimeType = "text/markdown",
            fileSizeBytes = 42_800L,
            tierName = "PRO",
            qaApprovedBy = "Amaka Eze (Senior Career Strategist)",
            qaApprovedAtEpochMs = now - 1_800_000L,
            isDownloadedOffline = false,
            localFilePath = null,
            previewSummary = "Step-by-step LinkedIn recruiter SEO checklist: headline formula, Featured section asset order, 30-day authority cadence, and UK/UAE recruiter search tags.",
            updatedAtEpochMs = now - 1_800_000L
        ),
        DeliverableEntity(
            id = "deliv_linkedin_banner_asset",
            engagementId = EngagementEntity.DEFAULT_ENGAGEMENT_ID,
            title = "Executive LinkedIn Custom Banner Asset",
            category = DeliverableType.DESIGN_ASSET,
            fileName = "ProClarity_Executive_Banner.png",
            mimeType = "image/png",
            fileSizeBytes = 940_000L,
            tierName = "PRO",
            qaApprovedBy = null,
            qaApprovedAtEpochMs = null,
            isDownloadedOffline = false,
            localFilePath = null,
            previewSummary = "1584x396 high-DPI LinkedIn header artwork aligned to your executive positioning pillars.",
            updatedAtEpochMs = now - 600_000L
        ),
        DeliverableEntity(
            id = "deliv_dossier_pdf",
            engagementId = EngagementEntity.DEFAULT_ENGAGEMENT_ID,
            title = "3-Page Executive Credentials Dossier",
            category = DeliverableType.PDF_REPORT,
            fileName = "ProClarity_Executive_Dossier.pdf",
            mimeType = "application/pdf",
            fileSizeBytes = 2_150_000L,
            tierName = "PRO",
            qaApprovedBy = null,
            qaApprovedAtEpochMs = null,
            isDownloadedOffline = false,
            localFilePath = null,
            previewSummary = "Board-ready 3-page credentials dossier highlighting governance outcomes, P&L ownership, and regional expansion track record.",
            updatedAtEpochMs = now
        )
    )

    val bookingDateOptions: List<String> = listOf(
        "Mon · Day 7",
        "Tue · Day 8",
        "Wed · Day 8",
        "Thu · Day 9",
        "Fri · Day 10"
    )

    val bookingTimeSlotOptions: List<String> = listOf(
        "09:00 WAT",
        "11:30 WAT",
        "14:00 WAT",
        "16:30 WAT"
    )

    val practitionerOptions: List<String> = listOf(
        "Amaka Eze · Senior Career Strategist",
        "Dr. Chidi Nwosu · Lead Psychometrician",
        "Tunde Adebayo · Executive Advisory Partner"
    )
}
