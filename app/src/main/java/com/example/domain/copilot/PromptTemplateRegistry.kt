package com.example.domain.copilot

import com.example.domain.model.AssembledPromptPayload
import com.example.domain.model.ClientContextForPrompt
import com.example.domain.model.CopilotServiceTrack
import com.example.domain.model.DeliverableType
import com.example.domain.model.PiiRedactionConfig
import com.example.domain.model.PromptTemplateSpec

object PromptTemplateRegistry {

    private const val ZERO_HALLUCINATION_DIRECTIVE =
        "ZERO-HALLUCINATION PROTOCOL:\n" +
            "1. Cite ONLY verified client intake facts, supplied psychometric percentiles, and explicitly provided statutory clauses.\n" +
            "2. NEVER fabricate employment dates, revenue metrics, employer names, academic credentials, or regulatory section numbers.\n" +
            "3. Mark any missing quantitative evidence as [VERIFY WITH CLIENT] rather than guessing."

    private const val STATUTORY_LEGAL_TAX_FLAG =
        "MANDATORY STATUTORY SIGN-OFF GATE:\n" +
            "This organisational compliance output touches statutory filings (CAC, NRS 2026 RC/NIN TIN alignment, NSITF, PENCOM, ITF, NDPC, or UK/US/UAE corporate filings). " +
            "Flag every filing checklist item with [REQUIRES LICENSED LEGAL / TAX SIGN-OFF BEFORE SUBMISSION]."

    val templates: List<PromptTemplateSpec> = listOf(
        // MODEST (6 templates)
        PromptTemplateSpec(
            id = "modest_cv_diagnostic",
            track = CopilotServiceTrack.MODEST,
            title = "2-Page ATS CV Diagnostic",
            scopeSummary = "Score formatting, ATS keyword density, impact verbs, and quantified evidence gaps across 2 pages.",
            outputFormat = "2-Page Structured Diagnostic Table",
            targetDeliverableCategory = DeliverableType.PDF_REPORT
        ),
        PromptTemplateSpec(
            id = "modest_marked_up_critique",
            track = CopilotServiceTrack.MODEST,
            title = "Marked-Up CV Critique",
            scopeSummary = "Line-by-line inline annotations flagging weak passive phrasing and missing measurable outcomes.",
            outputFormat = "Annotated DOCX Review",
            targetDeliverableCategory = DeliverableType.DOCX_CV
        ),
        PromptTemplateSpec(
            id = "modest_disc_brief",
            track = CopilotServiceTrack.MODEST,
            title = "4-Page DISC Brief",
            scopeSummary = "Synthesize primary DISC style, communication triggers, early-career strengths, and blind spots.",
            outputFormat = "4-Page Psychometric Brief (PDF)",
            targetDeliverableCategory = DeliverableType.PDF_REPORT
        ),
        PromptTemplateSpec(
            id = "modest_linkedin_polish",
            track = CopilotServiceTrack.MODEST,
            title = "LinkedIn Quick Polish",
            scopeSummary = "Craft a 220-character headline, About narrative, and 10 target recruiter skills.",
            outputFormat = "Markdown Optimisation Checklist",
            targetDeliverableCategory = DeliverableType.LINKEDIN_CHECKLIST
        ),
        PromptTemplateSpec(
            id = "modest_alignment_memo",
            track = CopilotServiceTrack.MODEST,
            title = "1-Page Career Alignment Memo",
            scopeSummary = "Map early-career psychometric fit to 2 immediate target roles and 90-day skill actions.",
            outputFormat = "1-Page Executive Memo",
            targetDeliverableCategory = DeliverableType.PDF_REPORT
        ),
        PromptTemplateSpec(
            id = "modest_call_agenda",
            track = CopilotServiceTrack.MODEST,
            title = "30-Min Call Agenda",
            scopeSummary = "Time-boxed 30-minute debrief script (5m rapport, 10m DISC, 10m CV fixes, 5m next steps).",
            outputFormat = "30-Minute Practitioner Run-of-Show",
            targetDeliverableCategory = DeliverableType.PDF_REPORT
        ),

        // PRO (6 templates)
        PromptTemplateSpec(
            id = "pro_achievement_cv",
            track = CopilotServiceTrack.PRO,
            title = "2-Page Achievement CV",
            scopeSummary = "Rewrite mid-career experience into STAR/CAR commercial achievement bullets calibrated for ATS parsing.",
            outputFormat = "2-Page Editable DOCX + PDF",
            linkedDeliverableId = "deliv_ats_cv_docx",
            targetDeliverableCategory = DeliverableType.DOCX_CV
        ),
        PromptTemplateSpec(
            id = "pro_disc_big5_report",
            track = CopilotServiceTrack.PRO,
            title = "12-Page DISC + Big Five Report",
            scopeSummary = "Cross-map DISC behavioural drivers with Big Five OCEAN percentiles, stress derailers, and leadership readiness.",
            outputFormat = "12-Page Psychometric Report (PDF)",
            linkedDeliverableId = "deliv_psychometric_pdf",
            targetDeliverableCategory = DeliverableType.PDF_REPORT
        ),
        PromptTemplateSpec(
            id = "pro_linkedin_banner_brief",
            track = CopilotServiceTrack.PRO,
            title = "Full LinkedIn + Banner Brief",
            scopeSummary = "Full recruiter-SEO LinkedIn overhaul plus 1584x396 visual banner copy and colour art direction.",
            outputFormat = "LinkedIn Pack + Banner Design Brief",
            linkedDeliverableId = "deliv_linkedin_banner_asset",
            targetDeliverableCategory = DeliverableType.DESIGN_ASSET
        ),
        PromptTemplateSpec(
            id = "pro_career_alignment_report",
            track = CopilotServiceTrack.PRO,
            title = "5-Page Career Alignment Report",
            scopeSummary = "Benchmark 4–8 yr competency trajectory across NG/UK/US/AE corridors with compensation positioning.",
            outputFormat = "5-Page Alignment Report (PDF)",
            linkedDeliverableId = "deliv_linkedin_checklist",
            targetDeliverableCategory = DeliverableType.PDF_REPORT
        ),
        PromptTemplateSpec(
            id = "pro_capability_dossier",
            track = CopilotServiceTrack.PRO,
            title = "3-Page Capability Dossier",
            scopeSummary = "Distill domain pillars, governance impact, and marquee case studies into a 3-page credential dossier.",
            outputFormat = "3-Page Credentials Dossier (PDF)",
            linkedDeliverableId = "deliv_dossier_pdf",
            targetDeliverableCategory = DeliverableType.PDF_REPORT
        ),
        PromptTemplateSpec(
            id = "pro_60min_roadmap",
            track = CopilotServiceTrack.PRO,
            title = "60-Min Roadmap",
            scopeSummary = "Structured 60-minute debrief & 6-month transition milestone plan covering target companies and networking.",
            outputFormat = "60-Minute Strategy Debrief Guide",
            targetDeliverableCategory = DeliverableType.PDF_REPORT
        ),

        // PREMIUM (7 templates)
        PromptTemplateSpec(
            id = "premium_exec_narrative_cv",
            track = CopilotServiceTrack.PREMIUM,
            title = "Board-Ready Executive Narrative CV",
            scopeSummary = "Craft C-suite/NED narrative CV foregrounding P&L stewardship, board governance, and M&A turnarounds.",
            outputFormat = "Board-Ready Executive CV (DOCX/PDF)",
            targetDeliverableCategory = DeliverableType.DOCX_CV
        ),
        PromptTemplateSpec(
            id = "premium_360_debrief",
            track = CopilotServiceTrack.PREMIUM,
            title = "360° Self-vs-Stakeholder Debrief",
            scopeSummary = "Analyse Hogan/psychometric blind spots by contrasting self-ratings with board, peer, and direct-report feedback.",
            outputFormat = "Executive 360° Synthesis Brief",
            targetDeliverableCategory = DeliverableType.PDF_REPORT
        ),
        PromptTemplateSpec(
            id = "premium_exec_linkedin_calendar",
            track = CopilotServiceTrack.PREMIUM,
            title = "Executive LinkedIn + Content Calendar",
            scopeSummary = "C-suite LinkedIn authority positioning paired with a 12-week thought-leadership publishing calendar.",
            outputFormat = "Executive LinkedIn & 12-Week Calendar",
            targetDeliverableCategory = DeliverableType.LINKEDIN_CHECKLIST
        ),
        PromptTemplateSpec(
            id = "premium_3_5yr_roadmap",
            track = CopilotServiceTrack.PREMIUM,
            title = "3–5 Yr Career RoadMap",
            scopeSummary = "Multi-horizon board/C-suite progression roadmap across Lagos, London, New York, and Dubai corridors.",
            outputFormat = "3–5 Year Visual RoadMap Spec",
            targetDeliverableCategory = DeliverableType.DESIGN_ASSET
        ),
        PromptTemplateSpec(
            id = "premium_csuite_dossier",
            track = CopilotServiceTrack.PREMIUM,
            title = "C-Suite Dossier",
            scopeSummary = "Nomination-committee ready executive biography, governance thesis, and board value proposition.",
            outputFormat = "C-Suite Board Dossier (PDF)",
            targetDeliverableCategory = DeliverableType.PDF_REPORT
        ),
        PromptTemplateSpec(
            id = "premium_bd_profile_kit",
            track = CopilotServiceTrack.PREMIUM,
            title = "Business Development Profile Kit",
            scopeSummary = "Advisory one-pager, speaking bio, and commercial capability deck narrative for retainer origination.",
            outputFormat = "BD Capability Profile Kit",
            targetDeliverableCategory = DeliverableType.PDF_REPORT
        ),
        PromptTemplateSpec(
            id = "premium_2hr_strategy_guide",
            track = CopilotServiceTrack.PREMIUM,
            title = "2-Hr Strategy Guide",
            scopeSummary = "Facilitator playbook for 120-min executive intensive + quarterly advisory checkpoints.",
            outputFormat = "2-Hour Executive Advisory Guide",
            targetDeliverableCategory = DeliverableType.PDF_REPORT
        ),

        // ORGANISATIONAL (4 templates)
        PromptTemplateSpec(
            id = "org_compliance_checklists",
            track = CopilotServiceTrack.ORGANISATIONAL,
            title = "CAC / NRS 2026 / NSITF / PENCOM / ITF / NDPC & UK/US/UAE Compliance Checklists",
            scopeSummary = "Cross-border statutory checklist spanning Nigerian corporate/tax/pension/data filings and UK/US/UAE expansion.",
            outputFormat = "Statutory Compliance Matrix",
            requiresLicensedLegalOrTaxSignOff = true,
            targetDeliverableCategory = DeliverableType.PDF_REPORT
        ),
        PromptTemplateSpec(
            id = "org_interview_rubrics",
            track = CopilotServiceTrack.ORGANISATIONAL,
            title = "Competency Interview Rubrics",
            scopeSummary = "Structured behavioural scoring rubrics (1–5 anchors) aligned to psychometric role benchmarks.",
            outputFormat = "Hiring Panel Rubric Pack",
            requiresLicensedLegalOrTaxSignOff = false,
            targetDeliverableCategory = DeliverableType.DOCX_CV
        ),
        PromptTemplateSpec(
            id = "org_evp_framework",
            track = CopilotServiceTrack.ORGANISATIONAL,
            title = "Employee Value Proposition (EVP)",
            scopeSummary = "Articulate employer brand pillars, total rewards framing, and talent attraction messaging.",
            outputFormat = "EVP Blueprint & Messaging Deck",
            requiresLicensedLegalOrTaxSignOff = false,
            targetDeliverableCategory = DeliverableType.PDF_REPORT
        ),
        PromptTemplateSpec(
            id = "org_hr_policy_outlines",
            track = CopilotServiceTrack.ORGANISATIONAL,
            title = "HR Policy Outlines",
            scopeSummary = "Draft Nigerian Labour Act & NDPC-aligned handbook structure flagging clauses requiring legal/tax counsel review.",
            outputFormat = "HR Policy & Governance Outline",
            requiresLicensedLegalOrTaxSignOff = true,
            targetDeliverableCategory = DeliverableType.DOCX_CV
        )
    )

    fun templatesForTrack(track: CopilotServiceTrack): List<PromptTemplateSpec> =
        templates.filter { it.track == track }

    fun findTemplateById(id: String): PromptTemplateSpec? =
        templates.firstOrNull { it.id == id }

    fun assemblePrompt(
        templateId: String,
        context: ClientContextForPrompt,
        redactionConfig: PiiRedactionConfig = PiiRedactionConfig()
    ): AssembledPromptPayload {
        val spec = findTemplateById(templateId)
            ?: throw IllegalArgumentException("Unknown prompt template ID: $templateId")

        val auditTags = mutableListOf<String>()
        if (redactionConfig.redactFullName) auditTags += "NAME_REDACTED"
        if (redactionConfig.redactContactDetails) auditTags += "CONTACT_REDACTED"
        if (redactionConfig.redactCurrentEmployer) auditTags += "EMPLOYER_REDACTED"
        if (redactionConfig.redactStatutoryIds) auditTags += "STATUTORY_ID_REDACTED"

        val safeName = if (redactionConfig.redactFullName) "[CLIENT_NAME_REDACTED]" else context.realFullName
        val safeEmail = if (redactionConfig.redactContactDetails) "[EMAIL_REDACTED]" else context.email
        val safePhone = if (redactionConfig.redactContactDetails) "[PHONE_REDACTED]" else context.phone
        val safeEmployer = if (redactionConfig.redactCurrentEmployer) "[CURRENT_EMPLOYER_REDACTED]" else context.currentEmployer
        val safeStatutory = if (redactionConfig.redactStatutoryIds) "[STATUTORY_ID_REDACTED]" else context.statutoryReference

        val redactedPsychometric = redactPiiText(context.psychometricSummary, context, redactionConfig)
        val redactedCv = redactPiiText(context.cvHighlights, context, redactionConfig)
        val redactedScope = redactPiiText(context.sectorComplianceScope, context, redactionConfig)

        val systemPrompt = buildString {
            appendLine("ROLE: Senior ProClarity Global Practitioner Copilot (${spec.track.label}).")
            appendLine("DELIVERABLE: ${spec.title} | FORMAT: ${spec.outputFormat}")
            appendLine()
            appendLine(ZERO_HALLUCINATION_DIRECTIVE)
            if (spec.requiresLicensedLegalOrTaxSignOff) {
                appendLine()
                appendLine(STATUTORY_LEGAL_TAX_FLAG)
            }
        }.trim()

        val userPayload = buildString {
            appendLine("=== VERIFIED CLIENT CONTEXT ===")
            appendLine("Client Alias: ${context.clientAlias}")
            appendLine("Name: $safeName")
            appendLine("Email: $safeEmail | Phone: $safePhone")
            appendLine("Current Employer: $safeEmployer")
            appendLine("Statutory Ref: $safeStatutory")
            appendLine("Target Markets: ${context.targetMarkets.joinToString(", ")}")
            appendLine("Target Roles: ${context.targetRoles.joinToString(", ")}")
            appendLine()
            appendLine("=== PSYCHOMETRIC SIGNALS ===")
            appendLine(redactedPsychometric)
            appendLine()
            appendLine("=== VERIFIED CV / ORGANISATIONAL HIGHLIGHTS ===")
            appendLine(redactedCv)
            if (redactedScope.isNotBlank()) {
                appendLine()
                appendLine("=== REGULATORY & EXPANSION SCOPE ===")
                appendLine(redactedScope)
            }
            appendLine()
            appendLine("=== TASK INSTRUCTION ===")
            appendLine("Generate ${spec.title} (${spec.outputFormat}).")
            appendLine("Scope: ${spec.scopeSummary}")
            if (spec.requiresLicensedLegalOrTaxSignOff) {
                appendLine("IMPORTANT: Append explicit [REQUIRES LICENSED LEGAL / TAX SIGN-OFF] notices on CAC, NRS 2026 RC/NIN TIN alignment, NSITF, PENCOM, ITF, NDPC, and UK/US/UAE statutory filings.")
            }
        }.trim()

        return AssembledPromptPayload(
            template = spec,
            systemPrompt = systemPrompt,
            userPayload = userPayload,
            redactionAuditTags = auditTags,
            requiresStatutoryDisclaimer = spec.requiresLicensedLegalOrTaxSignOff
        )
    }

    fun redactPiiText(
        rawText: String,
        context: ClientContextForPrompt,
        config: PiiRedactionConfig
    ): String {
        if (rawText.isBlank()) return ""
        var result = rawText

        if (config.redactFullName && context.realFullName.isNotBlank()) {
            result = result.replace(context.realFullName, "[CLIENT_NAME_REDACTED]", ignoreCase = true)
            context.realFullName.split(" ")
                .filter { it.length >= 3 }
                .forEach { token ->
                    result = result.replace(Regex("\\b${Regex.escape(token)}\\b", RegexOption.IGNORE_CASE), "[NAME_TOKEN_REDACTED]")
                }
        }

        if (config.redactCurrentEmployer && context.currentEmployer.isNotBlank()) {
            result = result.replace(context.currentEmployer, "[CURRENT_EMPLOYER_REDACTED]", ignoreCase = true)
        }

        if (config.redactContactDetails) {
            if (context.email.isNotBlank()) {
                result = result.replace(context.email, "[EMAIL_REDACTED]", ignoreCase = true)
            }
            if (context.phone.isNotBlank()) {
                result = result.replace(context.phone, "[PHONE_REDACTED]")
            }
            // Email regex
            result = result.replace(
                Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}"),
                "[EMAIL_REDACTED]"
            )
            // International / Nigerian phone regex
            result = result.replace(
                Regex("(\\+?\\d[\\d\\s-]{7,}\\d)"),
                "[PHONE_REDACTED]"
            )
        }

        if (config.redactStatutoryIds) {
            if (context.statutoryReference.isNotBlank()) {
                result = result.replace(context.statutoryReference, "[STATUTORY_ID_REDACTED]", ignoreCase = true)
            }
            result = result.replace(
                Regex("\\b(RC|NIN|TIN|BVN)[-:\\s]?[A-Za-z0-9]{5,}\\b", RegexOption.IGNORE_CASE),
                "[STATUTORY_ID_REDACTED]"
            )
        }

        return result
    }
}
