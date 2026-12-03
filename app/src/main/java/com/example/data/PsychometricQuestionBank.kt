package com.example.data

import com.example.domain.model.AssessmentQuestion
import com.example.domain.model.QuestionnaireType

object PsychometricQuestionBank {

    val likertScaleLabels: List<String> = listOf(
        "1 · Strongly Disagree",
        "2 · Disagree",
        "3 · Neutral",
        "4 · Agree",
        "5 · Strongly Agree"
    )

    val suggestedRoles: List<String> = listOf(
        "Product Manager",
        "Finance & Risk Lead",
        "Operations Manager",
        "Software Architect",
        "HR Business Partner",
        "Managing Director"
    )

    private val discBriefQuestions = listOf(
        AssessmentQuestion("db_1", 0, "Dominance (D)", "When project scope is ambiguous, I step in immediately to set direction and assign ownership."),
        AssessmentQuestion("db_2", 1, "Dominance (D)", "I prefer making fast, high-stakes decisions with 70% of the data rather than waiting for full consensus."),
        AssessmentQuestion("db_3", 2, "Influence (I)", "I energize cross-functional teams by framing ideas as compelling stories rather than spreadsheets alone."),
        AssessmentQuestion("db_4", 3, "Influence (I)", "Building rapport with unfamiliar stakeholders comes naturally to me during initial discovery calls."),
        AssessmentQuestion("db_5", 4, "Steadiness (S)", "Colleagues rely on me as a calm, predictable anchor when timelines shift unexpectedly."),
        AssessmentQuestion("db_6", 5, "Steadiness (S)", "I prefer refining reliable workflows incrementally over frequent, disruptive reorganisations."),
        AssessmentQuestion("db_7", 6, "Conscientiousness (C)", "I verify assumptions against primary numbers and compliance criteria before signing off."),
        AssessmentQuestion("db_8", 7, "Conscientiousness (C)", "Clear documentation and structured rubrics are essential for fair performance evaluation.")
    )

    private val discBig5Questions = listOf(
        AssessmentQuestion("db5_1", 0, "DISC · Dominance", "I challenge established processes directly when measurable outcomes are stalling."),
        AssessmentQuestion("db5_2", 1, "DISC · Influence", "I win buy-in across resistant departments by tailoring my narrative to each leader's priorities."),
        AssessmentQuestion("db5_3", 2, "DISC · Steadiness", "I maintain consistent delivery cadence even under competing executive requests."),
        AssessmentQuestion("db5_4", 3, "DISC · Conscientiousness", "Before presenting externally, I audit edge cases and regulatory risks thoroughly."),
        AssessmentQuestion("db5_5", 4, "Big Five · Openness", "I actively seek unfamiliar industry models and cross-border benchmarks to solve local problems."),
        AssessmentQuestion("db5_6", 5, "Big Five · Openness", "Abstract strategic frameworks excite me as much as concrete operational checklists."),
        AssessmentQuestion("db5_7", 6, "Big Five · Conscientiousness", "I track multi-week commitments systematically and rarely miss self-imposed milestones."),
        AssessmentQuestion("db5_8", 7, "Big Five · Extraversion", "Leading town halls, panels, or client pitches leaves me energized rather than drained."),
        AssessmentQuestion("db5_9", 8, "Big Five · Extraversion", "I proactively expand my professional network across target markets and corridors."),
        AssessmentQuestion("db5_10", 9, "Big Five · Agreeableness", "During tense negotiations, I prioritize preserving long-term institutional trust."),
        AssessmentQuestion("db5_11", 10, "Big Five · Agreeableness", "I give constructive feedback privately while elevating team wins publicly."),
        AssessmentQuestion("db5_12", 11, "Big Five · Emotional Stability", "Critical board or client pushback sharpens my focus without derailing my composure.")
    )

    private val hogan360Questions = listOf(
        AssessmentQuestion("h360_1", 0, "Ambition & Drive", "I benchmark my impact against regional C-suite standards rather than internal peer norms."),
        AssessmentQuestion("h360_2", 1, "Strategic Vision", "I consistently translate 3–5 year regulatory and market shifts into today's capital allocation."),
        AssessmentQuestion("h360_3", 2, "Governance & Prudence", "I embed statutory compliance (NRS, NDPC, PENCOM) as a competitive moat, not an afterthought."),
        AssessmentQuestion("h360_4", 3, "Derailer Check · Volatility", "Under sustained quarterly pressure, I remain measured rather than pushing teams abruptly."),
        AssessmentQuestion("h360_5", 4, "Derailer Check · Skepticism", "I balance healthy due-diligence skepticism with timely trust in delegated leaders."),
        AssessmentQuestion("h360_6", 5, "Derailer Check · Cautiousness", "Fear of reputational missteps rarely stops me from backing bold market expansion."),
        AssessmentQuestion("h360_7", 6, "Derailer Check · Boldness", "I welcome independent board challenge when I am convinced a strategic bet is right."),
        AssessmentQuestion("h360_8", 7, "Motive · Commercial", "Measurable EBITDA, revenue velocity, and unit economics drive my core decisions."),
        AssessmentQuestion("h360_9", 8, "Motive · Altruistic", "Developing next-generation African and diaspora talent is central to my leadership legacy."),
        AssessmentQuestion("h360_10", 9, "Motive · Power & Influence", "I actively shape industry standards through chambers, boards, and policy roundtables."),
        AssessmentQuestion("h360_11", 10, "360° · Peer Alignment", "Peers across Finance, Legal, and Tech describe me as transparent about trade-offs."),
        AssessmentQuestion("h360_12", 11, "360° · Direct Reports", "My direct reports know exactly how their KPIs connect to enterprise value."),
        AssessmentQuestion("h360_13", 12, "360° · Board Readiness", "I distill complex operational crises into crisp, 2-minute board decision memos."),
        AssessmentQuestion("h360_14", 13, "360° · Cross-Border Agility", "I adapt leadership tone smoothly across NG, UK, US, and UAE stakeholder norms."),
        AssessmentQuestion("h360_15", 14, "360° · Succession", "If I stepped away for 90 days, my leadership bench could sustain execution without stalling.")
    )

    fun getQuestions(type: QuestionnaireType): List<AssessmentQuestion> = when (type) {
        QuestionnaireType.DISC_BRIEF -> discBriefQuestions
        QuestionnaireType.DISC_BIG5 -> discBig5Questions
        QuestionnaireType.HOGAN_360 -> hogan360Questions
    }
}
