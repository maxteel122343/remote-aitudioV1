package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.ThemePreference
import com.example.ui.screens.BoardsAndGuidesScreen
import com.example.ui.screens.CompaniesScreen
import com.example.ui.screens.CompanyDetailScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.JobsScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.SourcesCatalogScreen
import com.example.ui.theme.RemoteWorkTheme
import com.example.ui.viewmodel.CatalogLoadState
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.MainViewModel
import kotlinx.serialization.Serializable

@Serializable data object DiscoverRoute
@Serializable data object CompaniesRoute
@Serializable data object JobsRoute
@Serializable data object ExploreRoute
@Serializable data object SavedRoute
@Serializable data class CompanyDetailRoute(val companyId: String)
@Serializable data object SourcesRoute

private data class TopLevelDestination(
    val route: Any,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val windowSizeClass = calculateWindowSizeClass(this)

            val darkTheme = when (uiState.preferences.themePreference) {
                ThemePreference.SYSTEM -> isSystemInDarkTheme()
                ThemePreference.LIGHT -> false
                ThemePreference.DARK -> true
            }

            RemoteWorkTheme(darkTheme = darkTheme) {
                RemoteWorkApp(
                    uiState = uiState,
                    viewModel = viewModel,
                    useNavRail = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RemoteWorkApp(
    uiState: MainUiState,
    viewModel: MainViewModel,
    useNavRail: Boolean
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination

    val topDestinations = listOf(
        TopLevelDestination(
            route = DiscoverRoute,
            label = "Discover",
            selectedIcon = Icons.Filled.Home,
            unselectedIcon = Icons.Outlined.Home,
            testTag = "nav_discover"
        ),
        TopLevelDestination(
            route = CompaniesRoute,
            label = "Companies",
            selectedIcon = Icons.Filled.Apartment,
            unselectedIcon = Icons.Outlined.Apartment,
            testTag = "nav_companies"
        ),
        TopLevelDestination(
            route = JobsRoute,
            label = "Jobs",
            selectedIcon = Icons.Filled.Work,
            unselectedIcon = Icons.Outlined.WorkOutline,
            testTag = "nav_jobs"
        ),
        TopLevelDestination(
            route = ExploreRoute,
            label = "Boards",
            selectedIcon = Icons.Filled.Explore,
            unselectedIcon = Icons.Outlined.Explore,
            testTag = "nav_explore"
        ),
        TopLevelDestination(
            route = SavedRoute,
            label = "Saved",
            selectedIcon = Icons.Filled.Bookmark,
            unselectedIcon = Icons.Outlined.BookmarkBorder,
            testTag = "nav_saved"
        )
    )

    val isTopLevel = currentDest == null || topDestinations.any { dest ->
        currentDest.hasRoute(dest.route::class)
    }

    val currentTitle = when {
        currentDest?.hasRoute<CompaniesRoute>() == true -> "Remote Companies"
        currentDest?.hasRoute<JobsRoute>() == true -> "Remote Jobs"
        currentDest?.hasRoute<ExploreRoute>() == true -> "Boards & Playbook"
        currentDest?.hasRoute<SavedRoute>() == true -> "Saved & Sources"
        else -> "RemoteWork"
    }

    fun navigateTopLevel(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    when (val load = uiState.loadState) {
        is CatalogLoadState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Indexing remote work sources…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        is CatalogLoadState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Unable to load catalog",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = load.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(onClick = { viewModel.loadData() }) {
                        Text("Retry")
                    }
                }
            }
        }
        is CatalogLoadState.Ready -> {
            Row(modifier = Modifier.fillMaxSize()) {
                if (useNavRail && isTopLevel) {
                    NavigationRail(
                        modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        topDestinations.forEach { dest ->
                            val selected = currentDest?.hasRoute(dest.route::class) == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    NavIconWithBadge(
                                        dest = dest,
                                        selected = selected,
                                        savedCount = uiState.preferences.totalSavedCount
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    contentWindowInsets = WindowInsets.safeDrawing,
                    topBar = {
                        if (isTopLevel && currentDest?.hasRoute<DiscoverRoute>() != true) {
                            TopAppBar(
                                title = { Text(currentTitle) },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.background
                                )
                            )
                        }
                    },
                    bottomBar = {
                        if (!useNavRail && isTopLevel) {
                            NavigationBar(
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                topDestinations.forEach { dest ->
                                    val selected = currentDest?.hasRoute(dest.route::class) == true
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTopLevel(dest.route) },
                                        icon = {
                                            NavIconWithBadge(
                                                dest = dest,
                                                selected = selected,
                                                savedCount = uiState.preferences.totalSavedCount
                                            )
                                        },
                                        label = { Text(dest.label) },
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = DiscoverRoute,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable<DiscoverRoute> {
                            DiscoverScreen(
                                uiState = uiState,
                                onNavigateCompanies = { navigateTopLevel(CompaniesRoute) },
                                onNavigateJobs = { region ->
                                    viewModel.updateJobRegion(region ?: "All")
                                    navigateTopLevel(JobsRoute)
                                },
                                onNavigateExplore = { segment ->
                                    viewModel.setExploreSegment(segment)
                                    navigateTopLevel(ExploreRoute)
                                },
                                onNavigateSources = { navController.navigate(SourcesRoute) },
                                onSelectCompany = { company ->
                                    navController.navigate(CompanyDetailRoute(company.id))
                                },
                                onSelectTechTag = { tech ->
                                    viewModel.setCompanyTechDirect(tech)
                                    navigateTopLevel(CompaniesRoute)
                                }
                            )
                        }

                        composable<CompaniesRoute> {
                            CompaniesScreen(
                                uiState = uiState,
                                onQueryChange = viewModel::updateCompanyQuery,
                                onRegionToggle = viewModel::updateCompanyRegion,
                                onPolicyToggle = viewModel::updateCompanyPolicy,
                                onTechToggle = viewModel::updateCompanyTech,
                                onSizeToggle = viewModel::updateCompanySize,
                                onToggleRemoteLed = viewModel::toggleRemoteLedFilter,
                                onToggleGlobalPay = viewModel::toggleGlobalPayFilter,
                                onClearFilters = viewModel::clearCompanyFilters,
                                onBookmarkToggle = viewModel::toggleCompanySaved,
                                onSelectCompany = { company ->
                                    navController.navigate(CompanyDetailRoute(company.id))
                                }
                            )
                        }

                        composable<JobsRoute> {
                            JobsScreen(
                                uiState = uiState,
                                onQueryChange = viewModel::updateJobQuery,
                                onRegionSelect = viewModel::updateJobRegion,
                                onBookmarkToggle = viewModel::toggleJobSaved
                            )
                        }

                        composable<ExploreRoute> {
                            BoardsAndGuidesScreen(
                                uiState = uiState,
                                onSegmentSelect = viewModel::setExploreSegment,
                                onQueryChange = viewModel::updateExploreQuery,
                                onBoardCategorySelect = viewModel::updateBoardCategory,
                                onResourceCategorySelect = viewModel::updateResourceCategory,
                                onBookmarkBoard = viewModel::toggleBoardSaved,
                                onBookmarkResource = viewModel::toggleResourceSaved
                            )
                        }

                        composable<SavedRoute> {
                            SavedScreen(
                                uiState = uiState,
                                onSelectCompany = { company ->
                                    navController.navigate(CompanyDetailRoute(company.id))
                                },
                                onToggleCompanySaved = viewModel::toggleCompanySaved,
                                onToggleJobSaved = viewModel::toggleJobSaved,
                                onToggleBoardSaved = viewModel::toggleBoardSaved,
                                onToggleResourceSaved = viewModel::toggleResourceSaved,
                                onThemeChange = viewModel::setThemePreference,
                                onOpenSources = { navController.navigate(SourcesRoute) }
                            )
                        }

                        composable<CompanyDetailRoute> { entry ->
                            val route = entry.toRoute<CompanyDetailRoute>()
                            val company = viewModel.getCompanyById(route.companyId)
                            CompanyDetailScreen(
                                company = company,
                                isSaved = route.companyId in uiState.preferences.savedCompanyIds,
                                onBack = { navController.popBackStack() },
                                onBookmarkToggle = { viewModel.toggleCompanySaved(route.companyId) },
                                onTechTagClick = { tech ->
                                    viewModel.setCompanyTechDirect(tech)
                                    navController.popBackStack()
                                    navigateTopLevel(CompaniesRoute)
                                }
                            )
                        }

                        composable<SourcesRoute> {
                            SourcesCatalogScreen(
                                sources = load.sources,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NavIconWithBadge(
    dest: TopLevelDestination,
    selected: Boolean,
    savedCount: Int
) {
    val icon = if (selected) dest.selectedIcon else dest.unselectedIcon
    if (dest.route == SavedRoute && savedCount > 0) {
        BadgedBox(
            badge = {
                Badge {
                    Text(if (savedCount > 99) "99+" else savedCount.toString())
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = dest.label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = dest.label)
    }
}
