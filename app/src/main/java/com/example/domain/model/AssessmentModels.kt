package com.example.domain.model

import androidx.compose.runtime.Immutable

enum class TargetMarket(val code: String, val displayName: String) {
    NG("NG", "Nigeria (NG)"),
    UK("UK", "United Kingdom (UK)"),
    US("US", "United States (US)"),
    AE("AE", "UAE (AE)")
}

enum class EngagementStage(val label: String, val stepOrder: Int) {
    ONBOARD("Onboard", 1),
    ASSESS("Assess", 2),
    ANALYSE("Analyse", 3)
}

enum class QuestionnaireType(
    val title: String,
    val subtitle: String,
    val estimatedMinutes: String,
    val alignedTier: String
) {
    DISC_BRIEF(
        title = "DISC Brief",
        subtitle = "Core behavioral communication & work-style diagnostic",
        estimatedMinutes = "10 min",
        alignedTier = "MODEST"
    ),
    DISC_BIG5(
        title = "DISC + Big Five",
        subtitle = "12-dimension behavioral, cognitive & leadership trait battery",
        estimatedMinutes = "12 min",
        alignedTier = "PRO"
    ),
    HOGAN_360(
        title = "Hogan + 360° Executive",
        subtitle = "Executive derailers, core motives & boardroom governance inventory",
        estimatedMinutes = "15 min",
        alignedTier = "PREMIUM"
    )
}

enum class SyncStatus {
    PENDING,
    SYNCED,
    FAILED
}

@Immutable
data class AssessmentQuestion(
    val id: String,
    val index: Int,
    val dimension: String,
    val prompt: String
)

@Immutable
data class CvAttachmentMetadata(
    val uriString: String,
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Long
) {
    val sizeFormatted: String
        get() {
            val kb = sizeBytes / 1024.0
            val mb = kb / 1024.0
            return if (mb >= 1.0) {
                String.format(java.util.Locale.US, "%.2f MB", mb)
            } else {
                String.format(java.util.Locale.US, "%.0f KB", kb.coerceAtLeast(1.0))
            }
        }
}
