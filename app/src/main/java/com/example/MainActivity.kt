package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.ai.configureAppCheck
import com.example.data.model.AnalysisUiState
import com.example.ui.navigation.AppRoutes
import com.example.ui.navigation.BottomNavDestination
import com.example.ui.screens.HistoryDetailScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ResultsScreen
import com.example.ui.theme.AnalisisDeportivoTheme
import com.example.ui.theme.ObsidianBackground
import com.example.ui.viewmodel.BettingAnalysisViewModel
import kotlinx.coroutines.launch

/**
 * Actividad principal que configura Firebase App Check antes de inicializar Compose
 * y aloja la navegación adaptativa entre Inicio, Resultados e Historial.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // PASO 1: Configurar Firebase App Check con el Intent de arranque antes de UI o ViewModels
        configureAppCheck(this, intent)

        // PASO 2: Habilitar diseño edge-to-edge con barras oscuras consistentes
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(ObsidianBackground.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(ObsidianBackground.toArgb())
        )

        // PASO 3: Renderizar la interfaz Compose
        setContent {
            AnalisisDeportivoTheme {
                AnalisisDeportivoApp()
            }
        }
    }
}

@Composable
fun AnalisisDeportivoApp() {
    val application = LocalContext.current.applicationContext as android.app.Application
    val viewModel: BettingAnalysisViewModel = viewModel(
        factory = BettingAnalysisViewModel.provideFactory(application)
    )

    val homeUiState by viewModel.homeUiState.collectAsStateWithLifecycle()
    val analysisUiState by viewModel.analysisUiState.collectAsStateWithLifecycle()
    val isCurrentResultSaved by viewModel.isCurrentResultSaved.collectAsStateWithLifecycle()
    val historyList by viewModel.historyList.collectAsStateWithLifecycle()
    val selectedHistoryDetail by viewModel.selectedHistoryDetail.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isTopLevelRoute = BottomNavDestination.entries.any { dest ->
        currentDestination?.hierarchy?.any { it.route == dest.route } == true
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val savedSnackbarText = stringResource(R.string.snackbar_saved)
    val deletedSnackbarText = stringResource(R.string.snackbar_deleted)

    fun navigateToTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavigationRail && isTopLevelRoute) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    BottomNavDestination.entries.forEach { dest ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route == dest.route
                        } == true
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateToTopLevel(dest.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = stringResource(dest.labelRes)
                                )
                            },
                            label = { Text(text = stringResource(dest.labelRes)) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag(dest.testTag)
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useNavigationRail && isTopLevelRoute) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            windowInsets = WindowInsets.navigationBars,
                            tonalElevation = 0.dp
                        ) {
                            BottomNavDestination.entries.forEach { dest ->
                                val selected = currentDestination?.hierarchy?.any {
                                    it.route == dest.route
                                } == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTopLevel(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) {
                                                dest.selectedIcon
                                            } else {
                                                dest.unselectedIcon
                                            },
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = AppRoutes.HOME,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    enterTransition = {
                        fadeIn(animationSpec = tween(220)) + slideIntoContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Start,
                            animationSpec = tween(220)
                        )
                    },
                    exitTransition = {
                        fadeOut(animationSpec = tween(180))
                    },
                    popEnterTransition = {
                        fadeIn(animationSpec = tween(220)) + slideIntoContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.End,
                            animationSpec = tween(220)
                        )
                    },
                    popExitTransition = {
                        fadeOut(animationSpec = tween(180))
                    }
                ) {
                    composable(AppRoutes.HOME) {
                        val isAnalyzing = analysisUiState is AnalysisUiState.Loading ||
                            analysisUiState is AnalysisUiState.Streaming
                        HomeScreen(
                            uiState = homeUiState,
                            isAnalyzing = isAnalyzing,
                            onDateSelected = viewModel::onDateSelected,
                            onLeagueSelected = viewModel::onLeagueSelected,
                            onHomeTeamSelected = viewModel::onHomeTeamSelected,
                            onAwayTeamSelected = viewModel::onAwayTeamSelected,
                            onAddCustomTeam = viewModel::addCustomTeamAndSelect,
                            onSwapTeams = viewModel::swapTeams,
                            onAddMatch = viewModel::addMatch,
                            onRemoveMatch = viewModel::removeMatch,
                            onAnalyzeMatches = {
                                viewModel.analyzeScheduledMatches()
                                navigateToTopLevel(AppRoutes.RESULTS)
                            }
                        )
                    }

                    composable(AppRoutes.RESULTS) {
                        ResultsScreen(
                            uiState = analysisUiState,
                            isSavedInHistory = isCurrentResultSaved,
                            canRetry = homeUiState.scheduledMatches.isNotEmpty(),
                            onRetry = viewModel::analyzeScheduledMatches,
                            onSaveToHistory = {
                                viewModel.saveCurrentAnalysisToHistory {
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(savedSnackbarText)
                                    }
                                }
                            },
                            onNavigateToHome = { navigateToTopLevel(AppRoutes.HOME) }
                        )
                    }

                    composable(AppRoutes.HISTORY) {
                        HistoryScreen(
                            historyItems = historyList,
                            onOpenDetail = { id ->
                                navController.navigate(AppRoutes.historyDetailRoute(id))
                            },
                            onDeleteItem = { id ->
                                viewModel.deleteHistoryEntry(id) {
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(deletedSnackbarText)
                                    }
                                }
                            }
                        )
                    }

                    composable(
                        route = AppRoutes.HISTORY_DETAIL,
                        arguments = listOf(
                            navArgument("analysisId") { type = NavType.LongType }
                        )
                    ) { backStackEntry ->
                        val analysisId = backStackEntry.arguments?.getLong("analysisId") ?: -1L
                        LaunchedEffect(analysisId) {
                            if (analysisId > 0L) {
                                viewModel.loadHistoryDetail(analysisId)
                            }
                        }
                        HistoryDetailScreen(
                            detail = selectedHistoryDetail,
                            onBack = { navController.popBackStack() },
                            onDelete = { id ->
                                viewModel.deleteHistoryEntry(id) {
                                    navController.popBackStack()
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(deletedSnackbarText)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
