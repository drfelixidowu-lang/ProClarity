package com.example.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Poll
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.GppGood
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Poll
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.LifecycleVaultRepository
import com.example.data.OfflineOnboardingRepository
import com.example.data.PractitionerCopilotRepository
import com.example.data.ProClarityRepository
import com.example.data.SponsorDashboardRepository
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.NdpaConsentManager
import com.example.data.local.ProClarityDatabase
import com.example.data.sync.WorkManagerSyncScheduler
import com.example.ui.consent.NdpaConsentGateScreen
import com.example.ui.assessment.AssessmentRunnerScreen
import com.example.ui.assessment.AssessmentRunnerViewModel
import com.example.ui.catalog.ServiceCatalogScreen
import com.example.ui.catalog.ServiceCatalogViewModel
import com.example.ui.copilot.PractitionerQueueScreen
import com.example.ui.copilot.PractitionerQueueViewModel
import com.example.ui.intake.OnboardingIntakeScreen
import com.example.ui.intake.OnboardingIntakeViewModel
import com.example.ui.outcome.OutcomeSurveyScreen
import com.example.ui.outcome.OutcomeSurveyViewModel
import com.example.ui.playbook.SectorPlaybookScreen
import com.example.ui.playbook.SectorPlaybookViewModel
import com.example.ui.recommender.TierRecommenderScreen
import com.example.ui.recommender.TierRecommenderViewModel
import com.example.ui.sponsor.SponsorCalculatorScreen
import com.example.ui.sponsor.SponsorCalculatorViewModel
import com.example.ui.sponsor.SponsorDashboardScreen
import com.example.ui.sponsor.SponsorDashboardViewModel
import com.example.ui.tracker.EngagementTrackerScreen
import com.example.ui.tracker.EngagementTrackerViewModel
import com.example.ui.vault.DeliverableVaultScreen
import com.example.ui.vault.DeliverableVaultViewModel

object ProClarityRoutes {
    const val ROUTE_CATALOG = "service_catalog"
    const val ROUTE_INTAKE = "onboarding_intake"
    const val ROUTE_ASSESS = "assessment_runner"
    const val ROUTE_TRACKER = "engagement_tracker"
    const val ROUTE_VAULT = "deliverable_vault"
    const val ROUTE_SURVEY = "outcome_survey"
    const val ROUTE_COPILOT = "practitioner_copilot"
    const val ROUTE_SPONSOR_DASHBOARD = "sponsor_dashboard"
    const val ROUTE_RECOMMENDER = "tier_recommender"
    const val ROUTE_PLAYBOOKS = "sector_playbooks"
    const val ROUTE_SPONSOR = "sponsor_calculator"
}

private data class NavDestinationItem(
    val route: String,
    val labelResId: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val primaryBottomDestinations = listOf(
    NavDestinationItem(
        route = ProClarityRoutes.ROUTE_CATALOG,
        labelResId = R.string.nav_catalog,
        selectedIcon = Icons.Filled.Layers,
        unselectedIcon = Icons.Outlined.Layers,
        testTag = "nav_catalog"
    ),
    NavDestinationItem(
        route = ProClarityRoutes.ROUTE_INTAKE,
        labelResId = R.string.nav_intake,
        selectedIcon = Icons.AutoMirrored.Filled.Assignment,
        unselectedIcon = Icons.AutoMirrored.Outlined.Assignment,
        testTag = "nav_intake"
    ),
    NavDestinationItem(
        route = ProClarityRoutes.ROUTE_ASSESS,
        labelResId = R.string.nav_assess,
        selectedIcon = Icons.Filled.Psychology,
        unselectedIcon = Icons.Outlined.Psychology,
        testTag = "nav_assess"
    ),
    NavDestinationItem(
        route = ProClarityRoutes.ROUTE_TRACKER,
        labelResId = R.string.nav_tracker,
        selectedIcon = Icons.Filled.Timeline,
        unselectedIcon = Icons.Outlined.Timeline,
        testTag = "nav_tracker"
    ),
    NavDestinationItem(
        route = ProClarityRoutes.ROUTE_SPONSOR,
        labelResId = R.string.nav_sponsor,
        selectedIcon = Icons.Filled.Calculate,
        unselectedIcon = Icons.Outlined.Calculate,
        testTag = "nav_sponsor"
    )
)

private val railDestinations = primaryBottomDestinations + listOf(
    NavDestinationItem(
        route = ProClarityRoutes.ROUTE_VAULT,
        labelResId = R.string.nav_vault,
        selectedIcon = Icons.Filled.FolderOpen,
        unselectedIcon = Icons.Outlined.FolderOpen,
        testTag = "nav_vault"
    ),
    NavDestinationItem(
        route = ProClarityRoutes.ROUTE_SURVEY,
        labelResId = R.string.nav_survey,
        selectedIcon = Icons.Filled.Poll,
        unselectedIcon = Icons.Outlined.Poll,
        testTag = "nav_survey"
    ),
    NavDestinationItem(
        route = ProClarityRoutes.ROUTE_COPILOT,
        labelResId = R.string.nav_copilot,
        selectedIcon = Icons.Filled.GppGood,
        unselectedIcon = Icons.Outlined.GppGood,
        testTag = "nav_copilot"
    ),
    NavDestinationItem(
        route = ProClarityRoutes.ROUTE_SPONSOR_DASHBOARD,
        labelResId = R.string.nav_sponsor_dashboard,
        selectedIcon = Icons.Filled.BarChart,
        unselectedIcon = Icons.Outlined.BarChart,
        testTag = "nav_sponsor_dashboard"
    ),
    NavDestinationItem(
        route = ProClarityRoutes.ROUTE_PLAYBOOKS,
        labelResId = R.string.nav_playbooks,
        selectedIcon = Icons.Filled.Map,
        unselectedIcon = Icons.Outlined.Map,
        testTag = "nav_playbooks"
    ),
    NavDestinationItem(
        route = ProClarityRoutes.ROUTE_RECOMMENDER,
        labelResId = R.string.nav_recommender,
        selectedIcon = Icons.Filled.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_recommender"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProClarityApp(
    repository: ProClarityRepository = remember { ProClarityRepository() },
    offlineRepositoryOverride: OfflineOnboardingRepository? = null,
    vaultRepositoryOverride: LifecycleVaultRepository? = null,
    copilotRepositoryOverride: PractitionerCopilotRepository? = null,
    sponsorDashboardRepositoryOverride: SponsorDashboardRepository? = null,
    ndpaConsentManagerOverride: NdpaConsentManager? = null,
    databaseOverride: ProClarityDatabase? = null
) {
    val context = LocalContext.current
    val consentManager = remember(ndpaConsentManagerOverride) {
        ndpaConsentManagerOverride ?: NdpaConsentManager(context)
    }
    val consentState by consentManager.consentState.collectAsStateWithLifecycle()
    if (!consentState.isConsentAccepted) {
        NdpaConsentGateScreen(
            onAcceptConsent = { outcomeConsent ->
                consentManager.acceptConsent(outcomeConsent)
            }
        )
        return
    }

    val database = remember(databaseOverride) {
        databaseOverride ?: ProClarityDatabase.getInstance(context)
    }
    val syncScheduler = remember { WorkManagerSyncScheduler(context) }

    val offlineRepository = remember(offlineRepositoryOverride) {
        offlineRepositoryOverride ?: OfflineOnboardingRepository(
            database = database,
            syncScheduler = syncScheduler
        )
    }
    val vaultRepository = remember(vaultRepositoryOverride) {
        vaultRepositoryOverride ?: LifecycleVaultRepository(
            database = database,
            syncScheduler = syncScheduler
        )
    }
    val copilotRepository = remember(copilotRepositoryOverride) {
        copilotRepositoryOverride ?: PractitionerCopilotRepository(
            database = database,
            syncScheduler = syncScheduler
        )
    }
    val sponsorDashboardRepository = remember(sponsorDashboardRepositoryOverride) {
        sponsorDashboardRepositoryOverride ?: SponsorDashboardRepository(
            database = database
        )
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route
    val isSecondaryScreen = currentRoute in setOf(
        ProClarityRoutes.ROUTE_RECOMMENDER,
        ProClarityRoutes.ROUTE_PLAYBOOKS,
        ProClarityRoutes.ROUTE_VAULT,
        ProClarityRoutes.ROUTE_SURVEY,
        ProClarityRoutes.ROUTE_COPILOT,
        ProClarityRoutes.ROUTE_SPONSOR_DASHBOARD
    )

    val catalogViewModel: ServiceCatalogViewModel = viewModel { ServiceCatalogViewModel(repository) }
    val recommenderViewModel: TierRecommenderViewModel = viewModel { TierRecommenderViewModel(repository) }
    val playbookViewModel: SectorPlaybookViewModel = viewModel { SectorPlaybookViewModel(repository) }
    val sponsorViewModel: SponsorCalculatorViewModel = viewModel { SponsorCalculatorViewModel(repository) }
    val intakeViewModel: OnboardingIntakeViewModel = viewModel {
        OnboardingIntakeViewModel(offlineRepository, createSavedStateHandle())
    }
    val assessmentViewModel: AssessmentRunnerViewModel = viewModel {
        AssessmentRunnerViewModel(offlineRepository, createSavedStateHandle())
    }
    val trackerViewModel: EngagementTrackerViewModel = viewModel {
        EngagementTrackerViewModel(offlineRepository, vaultRepository)
    }
    val vaultViewModel: DeliverableVaultViewModel = viewModel {
        DeliverableVaultViewModel(vaultRepository)
    }
    val surveyViewModel: OutcomeSurveyViewModel = viewModel {
        OutcomeSurveyViewModel(vaultRepository, offlineRepository)
    }
    val copilotViewModel: PractitionerQueueViewModel = viewModel {
        PractitionerQueueViewModel(copilotRepository)
    }
    val sponsorDashboardViewModel: SponsorDashboardViewModel = viewModel {
        SponsorDashboardViewModel(sponsorDashboardRepository)
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val topBarTitle = when (currentRoute) {
        ProClarityRoutes.ROUTE_RECOMMENDER -> stringResource(R.string.recommender_title)
        ProClarityRoutes.ROUTE_PLAYBOOKS -> stringResource(R.string.playbooks_title)
        ProClarityRoutes.ROUTE_VAULT -> stringResource(R.string.vault_title)
        ProClarityRoutes.ROUTE_SURVEY -> stringResource(R.string.survey_title)
        ProClarityRoutes.ROUTE_COPILOT -> stringResource(R.string.copilot_title)
        ProClarityRoutes.ROUTE_SPONSOR_DASHBOARD -> stringResource(R.string.sponsor_dashboard_title)
        else -> stringResource(R.string.brand_full_name)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = topBarTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    navigationIcon = {
                        if (isSecondaryScreen) {
                            IconButton(
                                onClick = { navController.popBackStack() },
                                modifier = Modifier.testTag("top_bar_back")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back"
                                )
                            }
                        }
                    },
                    actions = {
                        if (!isSecondaryScreen) {
                            IconButton(
                                onClick = { navController.navigate(ProClarityRoutes.ROUTE_COPILOT) },
                                modifier = Modifier.testTag("top_bar_copilot_action")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.GppGood,
                                    contentDescription = stringResource(R.string.nav_copilot),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = { navController.navigate(ProClarityRoutes.ROUTE_PLAYBOOKS) },
                                modifier = Modifier.testTag("top_bar_playbooks_action")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Map,
                                    contentDescription = stringResource(R.string.nav_playbooks),
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            }
                            IconButton(
                                onClick = { navController.navigate(ProClarityRoutes.ROUTE_RECOMMENDER) },
                                modifier = Modifier.testTag("top_bar_recommender_action")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = stringResource(R.string.nav_recommender),
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.primary
                    )
                )
            },
            bottomBar = {
                if (!useNavRail && !isSecondaryScreen) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        primaryBottomDestinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            val label = stringResource(dest.labelResId)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag(dest.testTag),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.tertiaryContainer
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        railDestinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            val label = stringResource(dest.labelResId)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ProClarityRoutes.ROUTE_CATALOG,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ProClarityRoutes.ROUTE_CATALOG) {
                        ServiceCatalogScreen(
                            viewModel = catalogViewModel,
                            onOpenRecommender = {
                                navController.navigate(ProClarityRoutes.ROUTE_RECOMMENDER)
                            },
                            onOpenSponsorWithPreset = { tier ->
                                sponsorViewModel.applyPreset(tier)
                                navigateTopLevel(ProClarityRoutes.ROUTE_SPONSOR)
                            }
                        )
                    }
                    composable(ProClarityRoutes.ROUTE_INTAKE) {
                        OnboardingIntakeScreen(
                            viewModel = intakeViewModel,
                            onStartAssessment = {
                                navigateTopLevel(ProClarityRoutes.ROUTE_ASSESS)
                            }
                        )
                    }
                    composable(ProClarityRoutes.ROUTE_ASSESS) {
                        AssessmentRunnerScreen(
                            viewModel = assessmentViewModel,
                            onOpenIntake = {
                                navigateTopLevel(ProClarityRoutes.ROUTE_INTAKE)
                            }
                        )
                    }
                    composable(ProClarityRoutes.ROUTE_TRACKER) {
                        EngagementTrackerScreen(
                            viewModel = trackerViewModel,
                            onOpenVault = {
                                navController.navigate(ProClarityRoutes.ROUTE_VAULT)
                            },
                            onOpenSurvey = {
                                navController.navigate(ProClarityRoutes.ROUTE_SURVEY)
                            }
                        )
                    }
                    composable(ProClarityRoutes.ROUTE_VAULT) {
                        DeliverableVaultScreen(
                            viewModel = vaultViewModel
                        )
                    }
                    composable(ProClarityRoutes.ROUTE_SURVEY) {
                        OutcomeSurveyScreen(
                            viewModel = surveyViewModel
                        )
                    }
                    composable(ProClarityRoutes.ROUTE_COPILOT) {
                        PractitionerQueueScreen(
                            viewModel = copilotViewModel,
                            onOpenClientVault = {
                                navController.navigate(ProClarityRoutes.ROUTE_VAULT)
                            }
                        )
                    }
                    composable(ProClarityRoutes.ROUTE_SPONSOR_DASHBOARD) {
                        SponsorDashboardScreen(
                            viewModel = sponsorDashboardViewModel
                        )
                    }
                    composable(ProClarityRoutes.ROUTE_RECOMMENDER) {
                        TierRecommenderScreen(
                            viewModel = recommenderViewModel,
                            onExploreCatalog = {
                                navigateTopLevel(ProClarityRoutes.ROUTE_CATALOG)
                            }
                        )
                    }
                    composable(ProClarityRoutes.ROUTE_PLAYBOOKS) {
                        SectorPlaybookScreen(
                            viewModel = playbookViewModel
                        )
                    }
                    composable(ProClarityRoutes.ROUTE_SPONSOR) {
                        SponsorCalculatorScreen(
                            viewModel = sponsorViewModel,
                            onOpenSponsorDashboard = {
                                navController.navigate(ProClarityRoutes.ROUTE_SPONSOR_DASHBOARD)
                            }
                        )
                    }
                }
            }
        }
    }
}
