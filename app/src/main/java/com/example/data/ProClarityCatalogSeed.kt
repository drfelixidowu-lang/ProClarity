package com.example.data

import com.example.domain.model.AlaCarteModule
import com.example.domain.model.CurrencyFormatter.nairaToKobo
import com.example.domain.model.IndividualTier
import com.example.domain.model.IndividualTierId
import com.example.domain.model.OrganisationalPricingUnit
import com.example.domain.model.OrganisationalServiceLine
import com.example.domain.model.SectorPlaybook
import com.example.domain.model.SponsorshipTier

object ProClarityCatalogSeed {

    val MODEST_UNIT_KOBO: Long = nairaToKobo(75_000L)
    val PRO_UNIT_KOBO: Long = nairaToKobo(185_000L)
    val PREMIUM_UNIT_KOBO: Long = nairaToKobo(425_000L)
    val WORKSHOP_UNIT_KOBO: Long = nairaToKobo(450_000L)

    val individualTiers: List<IndividualTier> = listOf(
        IndividualTier(
            id = "tier_modest",
            tierId = IndividualTierId.MODEST,
            name = "MODEST",
            experienceRange = "0–3 yrs",
            priceKobo = MODEST_UNIT_KOBO,
            turnaroundTime = "5–7 business days",
            tagline = "Foundational Clarity & Market Readiness",
            consultationSummary = "30-min call",
            deliverables = listOf(
                "30-min call",
                "DISC 4-page brief",
                "2-page CV Diagnostic",
                "Marked-up CV",
                "LinkedIn Quick Polish",
                "1-page Career Alignment Memo"
            ),
            idealFor = "Graduates, NYSC alumni, analysts, and early-career professionals building credible market entry."
        ),
        IndividualTier(
            id = "tier_pro",
            tierId = IndividualTierId.PRO,
            name = "PRO",
            experienceRange = "4–8 yrs",
            priceKobo = PRO_UNIT_KOBO,
            turnaroundTime = "7–10 business days",
            tagline = "Mid-Career Authority & ATS Precision",
            consultationSummary = "60-min session",
            deliverables = listOf(
                "60-min session",
                "DISC + Big Five 12-page report",
                "ATS CV ReVAMP Word/PDF",
                "Full LinkedIn + Banner",
                "5-page Career Alignment Report",
                "3-page Dossier"
            ),
            idealFor = "Team leads, specialists, and rising managers stepping into regional or multinational roles."
        ),
        IndividualTier(
            id = "tier_premium",
            tierId = IndividualTierId.PREMIUM,
            name = "PREMIUM",
            experienceRange = "8+ yrs / 15+ C-suite bespoke",
            priceKobo = PREMIUM_UNIT_KOBO,
            turnaroundTime = "10–14 business days",
            tagline = "Executive Narrative & Boardroom Architecture",
            consultationSummary = "2-hr session + quarterly advisory",
            deliverables = listOf(
                "2-hr session + quarterly advisory",
                "Deep psychometric + 360° report",
                "Executive Narrative CV",
                "Executive LinkedIn + Content Calendar",
                "3–5 yr Visual Career RoadMap",
                "C-Suite Dossier",
                "Business Development Profile Kit"
            ),
            idealFor = "VPs, Directors, Managing Partners, Founders, and C-Suite leaders navigating board appointments or global mobility."
        )
    )

    val alaCarteModules: List<AlaCarteModule> = listOf(
        AlaCarteModule(
            id = "mod_linkedin",
            name = "LinkedIn Evaluation & Optimisation",
            priceKobo = nairaToKobo(105_000L),
            turnaroundTime = "4–5 business days",
            summary = "Keyword-indexed headline, authority summary, featured media strategy, and recruiter visibility tune-up.",
            deliverables = listOf(
                "Profile score & recruiter SEO audit",
                "Rewritten Headline & About narrative",
                "Experience bullet alignment & banner brief"
            )
        ),
        AlaCarteModule(
            id = "mod_dossier",
            name = "Dossier Building & Crafting",
            priceKobo = nairaToKobo(155_000L),
            turnaroundTime = "5–7 business days",
            summary = "High-trust executive credentials pack designed for board nominations, advisory seats, and institutional bids.",
            deliverables = listOf(
                "Multi-page Executive Credentials Dossier",
                "Quantified impact & governance highlights",
                "Print-ready and digital PDF layout"
            )
        ),
        AlaCarteModule(
            id = "mod_roadmap",
            name = "Career RoadMap Development",
            priceKobo = nairaToKobo(195_000L),
            turnaroundTime = "6–8 business days",
            summary = "Multi-horizon career architecture mapping target roles, capability bridges, and compensation milestones.",
            deliverables = listOf(
                "3–5 year role & skill progression blueprint",
                "Gap analysis & credential sequencing",
                "60-min strategy calibration walkthrough"
            )
        ),
        AlaCarteModule(
            id = "mod_personality_cv",
            name = "Personality & CV Integration",
            priceKobo = nairaToKobo(135_000L),
            turnaroundTime = "5–7 business days",
            summary = "Aligns psychometric behavioral strengths directly into accomplishment-driven CV storytelling.",
            deliverables = listOf(
                "Psychometric trait-to-competency mapping",
                "Integrated ATS CV rewrite",
                "Interview positioning talking points"
            )
        ),
        AlaCarteModule(
            id = "mod_exec_personality",
            name = "Executive Personality Report",
            priceKobo = nairaToKobo(115_000L),
            turnaroundTime = "3–5 business days",
            summary = "Comprehensive behavioural & leadership style synthesis covering decision risk, communication, and blind spots.",
            deliverables = listOf(
                "DISC + Big Five leadership profile",
                "Stress & conflict response matrix",
                "45-min executive debrief session"
            )
        ),
        AlaCarteModule(
            id = "mod_branding_kit",
            name = "Personal Branding Kit",
            priceKobo = nairaToKobo(165_000L),
            turnaroundTime = "6–8 business days",
            summary = "Cohesive executive identity package spanning bios, speaker one-pager, LinkedIn visual banner, and tone guide.",
            deliverables = listOf(
                "Short, medium & keynote bios",
                "Custom LinkedIn banner & visual guidelines",
                "Thought-leadership pillar playbook"
            )
        )
    )

    val organisationalServiceLines: List<OrganisationalServiceLine> = listOf(
        OrganisationalServiceLine(
            id = "org_compliance",
            name = "Business Registration & Compliance",
            startingPriceKobo = nairaToKobo(250_000L),
            pricingUnit = OrganisationalPricingUnit.FLAT_FROM,
            priceDisplayLabel = "from ₦250,000",
            summary = "End-to-end corporate statutory setup, tax identity alignment, and Nigerian regulatory readiness.",
            scopeItems = listOf(
                "CAC incorporation & post-incorporation filings",
                "NRS 2026 RC/NIN TIN alignment",
                "NSITF, PENCOM, ITF & NDPC compliance onboarding"
            ),
            complianceTags = listOf("CAC", "NRS 2026 RC/NIN TIN", "NSITF", "PENCOM", "ITF", "NDPC")
        ),
        OrganisationalServiceLine(
            id = "org_ld",
            name = "Learning & Development",
            startingPriceKobo = nairaToKobo(300_000L),
            pricingUnit = OrganisationalPricingUnit.PER_SESSION,
            priceDisplayLabel = "from ₦300,000/session",
            summary = "High-impact workforce capability workshops grounded in behavioral diagnostics and measurable workplace transfer.",
            scopeItems = listOf(
                "Custom cohort curriculum & diagnostic pre-work",
                "Facilitated executive or team workshop session",
                "Post-session capability transfer scorecard"
            ),
            complianceTags = listOf("ITF-Ready", "DISC Team Lab", "Cohort L&D")
        ),
        OrganisationalServiceLine(
            id = "org_hr_consulting",
            name = "HR Consulting & Policy Design",
            startingPriceKobo = nairaToKobo(400_000L),
            pricingUnit = OrganisationalPricingUnit.FLAT_FROM,
            priceDisplayLabel = "from ₦400,000",
            summary = "Modern employee handbooks, performance appraisal systems, and compliant HR governance frameworks.",
            scopeItems = listOf(
                "Employee handbook & statutory workplace policies",
                "Performance management & KPI architecture",
                "Compensation band & role grading structure"
            ),
            complianceTags = listOf("NDPC Data Policy", "Labour Law", "Governance")
        ),
        OrganisationalServiceLine(
            id = "org_talent_strategy",
            name = "Talent Strategy & Profiling",
            startingPriceKobo = nairaToKobo(450_000L),
            pricingUnit = OrganisationalPricingUnit.FLAT_FROM,
            priceDisplayLabel = "from ₦450,000",
            summary = "Psychometric team mapping, succession pipelines, and competency benchmarking for high-stakes growth.",
            scopeItems = listOf(
                "Role-fit psychometric benchmarking",
                "High-potential succession & retention mapping",
                "Team cognitive & behavioral diversity audit"
            ),
            complianceTags = listOf("Psychometrics", "Succession", "360° Audit")
        ),
        OrganisationalServiceLine(
            id = "org_employer_branding",
            name = "Employer Branding & Recruitment",
            startingPriceKobo = nairaToKobo(550_000L),
            pricingUnit = OrganisationalPricingUnit.FLAT_FROM,
            priceDisplayLabel = "from ₦550,000",
            summary = "Employee Value Proposition (EVP) architecture and structured talent acquisition for scarce specialists.",
            scopeItems = listOf(
                "EVP messaging & career page positioning",
                "Structured scorecard interviewing framework",
                "Shortlist psychometric & dossier vetting"
            ),
            complianceTags = listOf("EVP Design", "Executive Search", "Scorecards")
        ),
        OrganisationalServiceLine(
            id = "org_exec_leadership",
            name = "Executive & Leadership Development",
            startingPriceKobo = nairaToKobo(750_000L),
            pricingUnit = OrganisationalPricingUnit.PER_LEADER,
            priceDisplayLabel = "from ₦750,000/leader",
            summary = "Intensive 1-on-1 leadership transformation combining 360° diagnostics, board coaching, and strategic advisory.",
            scopeItems = listOf(
                "Deep psychometric & 360° stakeholder feedback",
                "Quarterly executive advisory & coaching cadence",
                "Leadership transition & boardroom presence plan"
            ),
            complianceTags = listOf("C-Suite", "360° Feedback", "Board Coaching")
        ),
        OrganisationalServiceLine(
            id = "org_strategic_advisory",
            name = "Strategic Advisory & Partnerships",
            startingPriceKobo = null,
            pricingUnit = OrganisationalPricingUnit.CUSTOM,
            priceDisplayLabel = "Custom",
            summary = "Embedded strategic people partnership for scaling firms, SME HR outsourcing, people analytics, and cross-border expansion.",
            scopeItems = listOf(
                "SME HR outsourcing & fractional Chief People Officer",
                "People analytics & board workforce dashboards",
                "UK/US/UAE expansion market & talent entry"
            ),
            complianceTags = listOf("SME HR Outsourcing", "People Analytics", "UK/US/UAE Expansion")
        )
    )

    val sponsorshipTiers: List<SponsorshipTier> = listOf(
        SponsorshipTier(
            id = "sponsor_pathfinder",
            name = "Pathfinder",
            badge = "Early-Career Cohort",
            modestCount = 100,
            proCount = 0,
            premiumCount = 0,
            workshopCount = 0,
            totalPriceKobo = nairaToKobo(7_500_000L),
            allocationSummary = "100 MODEST",
            impactHighlight = "Equips 100 early-career talent with DISC briefs, CV diagnostics, LinkedIn polish & career alignment memos."
        ),
        SponsorshipTier(
            id = "sponsor_catalyst",
            name = "Catalyst",
            badge = "Mid-Career Acceleration",
            modestCount = 0,
            proCount = 50,
            premiumCount = 0,
            workshopCount = 0,
            totalPriceKobo = nairaToKobo(9_250_000L),
            allocationSummary = "50 PRO",
            impactHighlight = "Upgrades 50 mid-career professionals with Big Five + DISC reports, ATS CVs, LinkedIn banners & 3-page dossiers."
        ),
        SponsorshipTier(
            id = "sponsor_architect",
            name = "Architect",
            badge = "Executive Fellowship",
            modestCount = 0,
            proCount = 0,
            premiumCount = 20,
            workshopCount = 0,
            totalPriceKobo = nairaToKobo(8_500_000L),
            allocationSummary = "20 PREMIUM",
            impactHighlight = "Positions 20 senior leaders with 360° reports, narrative CVs, 3–5 yr roadmaps & quarterly executive advisory."
        ),
        SponsorshipTier(
            id = "sponsor_institutional",
            name = "Institutional Partner",
            badge = "Campus & Enterprise L&D",
            modestCount = 0,
            proCount = 0,
            premiumCount = 0,
            workshopCount = 10,
            totalPriceKobo = nairaToKobo(4_500_000L),
            allocationSummary = "10 workshops",
            impactHighlight = "Delivers 10 facilitated employability, compliance, or leadership capability workshops across partner institutions."
        ),
        SponsorshipTier(
            id = "sponsor_founding_regional",
            name = "Founding Regional Partner",
            badge = "Flagship Ecosystem Anchor",
            modestCount = 500,
            proCount = 0,
            premiumCount = 0,
            workshopCount = 10,
            totalPriceKobo = nairaToKobo(42_000_000L),
            allocationSummary = "500 MODEST + 10 workshops",
            impactHighlight = "Regional workforce transformation combining 500 MODEST career toolkits with 10 live institutional workshops."
        )
    )

    val sectorPlaybooks: List<SectorPlaybook> = listOf(
        SectorPlaybook(
            id = "sector_fintech",
            sectorName = "Financial Services & Fintech",
            corridorBadge = "Lagos · London · Dubai",
            summary = "High-compliance talent architecture for banks, PSPs, microfinance institutions, and cross-border fintechs.",
            regulatoryAnchors = listOf(
                "NDPC data privacy governance for customer & HR systems",
                "NRS 2026 RC/NIN TIN alignment & CAC filings",
                "NSITF, PENCOM & ITF statutory workforce audits"
            ),
            talentChallenges = listOf(
                "High attrition among compliance, risk & product engineering leads",
                "Executive readiness for CBN / FCA / DFSA licensing reviews",
                "Translating technical delivery into board-grade dossiers"
            ),
            recommendedOrgServiceIds = listOf("org_compliance", "org_talent_strategy", "org_exec_leadership"),
            recommendedIndividualTierId = IndividualTierId.PRO,
            recommendedModuleIds = listOf("mod_dossier", "mod_exec_personality"),
            ninetyDayRoadmap = listOf(
                "Days 1–30: Audit CAC, NRS 2026 TIN, NDPC & statutory HR compliance",
                "Days 31–60: Run DISC + Big Five profiling across leadership & risk teams",
                "Days 61–90: Finalize executive dossiers & succession retention bands"
            )
        ),
        SectorPlaybook(
            id = "sector_energy",
            sectorName = "Energy, Oil & Gas and Renewables",
            corridorBadge = "Port Harcourt · Lagos · Houston",
            summary = "Technical-to-executive transition and statutory workforce readiness for upstream, midstream, and clean-energy operators.",
            regulatoryAnchors = listOf(
                "ITF training contribution alignment & local content documentation",
                "PENCOM, NSITF & contractor workforce compliance",
                "CAC & NRS 2026 RC/NIN TIN corporate governance"
            ),
            talentChallenges = listOf(
                "Senior engineers struggling to articulate commercial leadership value",
                "Succession gaps as veteran technical directors retire",
                "Bid-ready credential dossiers for consortium & JV tenders"
            ),
            recommendedOrgServiceIds = listOf("org_ld", "org_hr_consulting", "org_exec_leadership"),
            recommendedIndividualTierId = IndividualTierId.PREMIUM,
            recommendedModuleIds = listOf("mod_dossier", "mod_roadmap"),
            ninetyDayRoadmap = listOf(
                "Days 1–30: Standardize engineering competency & HR policy manuals",
                "Days 31–60: Deploy 360° diagnostics for field-to-board leadership tracks",
                "Days 61–90: Build consortium C-Suite dossiers & quarterly advisory cadence"
            )
        ),
        SectorPlaybook(
            id = "sector_tech",
            sectorName = "Technology, SaaS & Telecoms",
            corridorBadge = "Lagos · Nairobi · UK/US Remote",
            summary = "Employer branding, global remote positioning, and scalable people analytics for venture-backed and enterprise tech.",
            regulatoryAnchors = listOf(
                "NDPC cross-border employee & talent data compliance",
                "CAC & NRS 2026 RC/NIN TIN readiness for institutional due diligence",
                "UK/US/UAE entity & distributed talent advisory"
            ),
            talentChallenges = listOf(
                "Specialist ICs moving into Staff/VP roles without leadership alignment",
                "Competing with global remote offers via stronger EVP & branding",
                "Fragmented LinkedIn & executive presence during Series A/B raises"
            ),
            recommendedOrgServiceIds = listOf("org_employer_branding", "org_talent_strategy", "org_strategic_advisory"),
            recommendedIndividualTierId = IndividualTierId.PRO,
            recommendedModuleIds = listOf("mod_linkedin", "mod_branding_kit"),
            ninetyDayRoadmap = listOf(
                "Days 1–30: Refresh EVP scorecards & founder personal branding kits",
                "Days 31–60: Benchmark product & engineering pods with psychometric fit",
                "Days 61–90: Implement people analytics & UK/US/UAE expansion playbook"
            )
        ),
        SectorPlaybook(
            id = "sector_healthcare",
            sectorName = "Healthcare, Pharma & Diagnostics",
            corridorBadge = "Abuja · Lagos · Global Diaspora",
            summary = "Clinical leadership development, statutory HR policy design, and structured career roadmaps for medical professionals.",
            regulatoryAnchors = listOf(
                "NDPC patient & workforce data protection protocols",
                "CAC, PENCOM, NSITF & ITF hospital compliance alignment",
                "Standardized HR disciplinary & shift-governance handbooks"
            ),
            talentChallenges = listOf(
                "Retaining specialist clinicians and lab directors",
                "Transitioning medical practitioners into health-tech or hospital CEOs",
                "Building credible international dossiers for fellowships & boards"
            ),
            recommendedOrgServiceIds = listOf("org_hr_consulting", "org_ld", "org_compliance"),
            recommendedIndividualTierId = IndividualTierId.PRO,
            recommendedModuleIds = listOf("mod_personality_cv", "mod_roadmap"),
            ninetyDayRoadmap = listOf(
                "Days 1–30: Deploy compliant clinical HR handbook & NDPC safeguards",
                "Days 31–60: Deliver L&D workshops on patient-centric team leadership",
                "Days 61–90: Equip lead practitioners with PRO & Roadmap blueprints"
            )
        ),
        SectorPlaybook(
            id = "sector_development",
            sectorName = "Development, NGOs & Public Institutions",
            corridorBadge = "Abuja · Regional West Africa",
            summary = "Grant-ready governance, large-scale youth employability cohorts, and institutional capacity workshops.",
            regulatoryAnchors = listOf(
                "CAC incorporated trustees & NRS 2026 tax compliance alignment",
                "PENCOM, NSITF & donor-audited HR policy documentation",
                "Transparent beneficiary impact tracking for cohort MOUs"
            ),
            talentChallenges = listOf(
                "Scaling early-career readiness across 100–500 youth beneficiaries",
                "Standardizing M&E and leadership capability across regional offices",
                "Preparing program directors for multilateral executive appointments"
            ),
            recommendedOrgServiceIds = listOf("org_ld", "org_hr_consulting", "org_compliance"),
            recommendedIndividualTierId = IndividualTierId.MODEST,
            recommendedModuleIds = listOf("mod_personality_cv", "mod_linkedin"),
            ninetyDayRoadmap = listOf(
                "Days 1–30: Structure Cohort MOU & baseline psychometric profiling",
                "Days 31–60: Roll out MODEST diagnostics & institutional L&D workshops",
                "Days 61–90: Publish verified cohort placement & readiness metrics"
            )
        ),
        SectorPlaybook(
            id = "sector_sme_expansion",
            sectorName = "Growth SMEs & UK / US / UAE Expansion",
            corridorBadge = "Lagos · London · Austin · Dubai",
            summary = "Fractional HR outsourcing, statutory cleanup, and international market-entry positioning for ambitious founders.",
            regulatoryAnchors = listOf(
                "Full CAC, NRS 2026 RC/NIN TIN, NSITF, PENCOM, ITF & NDPC pack",
                "Cross-border corporate & talent readiness (UK/US/UAE)",
                "Board-ready people analytics & investor governance memos"
            ),
            talentChallenges = listOf(
                "Founder bottleneck across hiring, compliance, and business development",
                "Lack of executive Business Development Profile Kits for foreign partners",
                "Need for outsourced HR operations before opening a foreign desk"
            ),
            recommendedOrgServiceIds = listOf("org_strategic_advisory", "org_compliance", "org_employer_branding"),
            recommendedIndividualTierId = IndividualTierId.PREMIUM,
            recommendedModuleIds = listOf("mod_branding_kit", "mod_dossier"),
            ninetyDayRoadmap = listOf(
                "Days 1–30: Clear CAC/NRS 2026 compliance & stand up SME HR outsourcing",
                "Days 31–60: Build founder PREMIUM C-Suite Dossier & BD Profile Kit",
                "Days 61–90: Activate UK/US/UAE expansion & structured key-hire search"
            )
        )
    )
}
