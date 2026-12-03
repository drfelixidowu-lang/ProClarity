package com.example.domain.model

import androidx.compose.runtime.Immutable

enum class TimelineMode(val label: String) {
    INDIVIDUAL("Individual (8 Stages · Days 1–10)"),
    ORGANISATIONAL("Organisational (7 Stages)")
}

enum class MilestoneStatus(val label: String) {
    COMPLETED("Completed"),
    IN_PROGRESS("In Progress"),
    UPCOMING("Upcoming")
}

@Immutable
data class EngagementMilestone(
    val id: String,
    val stepNumber: Int,
    val code: String,
    val title: String,
    val description: String,
    val slaWindow: String,
    val slaCountdownLabel: String,
    val status: MilestoneStatus
)

enum class DeliverableType(val label: String) {
    PDF_REPORT("PDF Report"),
    DOCX_CV("DOCX CV"),
    LINKEDIN_CHECKLIST("LinkedIn Checklist"),
    DESIGN_ASSET("Design Asset")
}

enum class StrategyCallDuration(
    val minutes: Int,
    val tierLabel: String,
    val description: String
) {
    MIN_30(30, "MODEST (30 min)", "Focused CV diagnostic & DISC brief debrief"),
    MIN_60(60, "PRO (60 min)", "DISC + Big Five synthesis, ATS CV & career alignment call"),
    MIN_120(120, "PREMIUM (120 min)", "Deep 360° executive strategy & 3–5 yr roadmap session")
}

enum class EmploymentOutcomeStatus(val label: String) {
    EMPLOYED_NEW_ROLE("Employed — New Role"),
    PROMOTED_INTERNALLY("Promoted Internally"),
    RETAINED_EXPANDED("Retained & Expanded Scope"),
    BOARD_APPOINTMENT("Board / Advisory Appointment"),
    ACTIVELY_INTERVIEWING("Actively Interviewing"),
    ENTREPRENEURIAL_TRANSITION("Entrepreneurship / Venture")
}
