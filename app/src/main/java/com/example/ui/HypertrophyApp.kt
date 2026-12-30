package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.domain.model.SessionType
import com.example.ui.dashboard.TodayScreen
import com.example.ui.guide.GuideAnalyticsScreen
import com.example.ui.log.TrainingLogScreen
import com.example.ui.profile.ProfileScreen
import com.example.ui.theme.HypertrophyTheme
import com.example.ui.workout.ActiveWorkoutScreen

const val ROUTE_TODAY = "today"
const val ROUTE_TRAINING_LOG = "training_log"
const val ROUTE_GUIDE = "guide"
const val ROUTE_PROFILE = "profile"
const val ROUTE_ACTIVE_WORKOUT = "active_workout/{week}/{session}"

private data class BottomNavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val TOP_LEVEL_DESTINATIONS = listOf(
    BottomNavDestination(
        route = ROUTE_TODAY,
        label = "Today",
        selectedIcon = Icons.Filled.FitnessCenter,
        unselectedIcon = Icons.Outlined.FitnessCenter,
        testTag = "nav_today",
    ),
    BottomNavDestination(
        route = ROUTE_TRAINING_LOG,
        label = "Training Log",
        selectedIcon = Icons.Filled.TableChart,
        unselectedIcon = Icons.Outlined.TableChart,
        testTag = "nav_training_log",
    ),
    BottomNavDestination(
        route = ROUTE_GUIDE,
        label = "Guide",
        selectedIcon = Icons.Filled.Analytics,
        unselectedIcon = Icons.Outlined.Analytics,
        testTag = "nav_guide",
    ),
    BottomNavDestination(
        route = ROUTE_PROFILE,
        label = "Profile",
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_profile",
    ),
)

@Composable
fun HypertrophyApp(
    mainViewModel: MainAppViewModel,
    onDarkThemeChanged: (Boolean) -> Unit = {},
) {
    val state by mainViewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val isWorkoutActive = currentDestination?.route?.startsWith("active_workout") == true

    HypertrophyTheme(
        darkTheme = state.profile.darkThemeEnabled,
        dynamicColor = state.profile.dynamicColorEnabled,
    ) {
        if (!state.isReady) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            return@HypertrophyTheme
        }

        val navigateTopLevel: (String) -> Unit = { route ->
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        val launchWorkout: (Int, SessionType) -> Unit = { week, session ->
            navController.navigate("active_workout/$week/${session.code}") {
                launchSingleTop = true
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 600.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (!isWorkoutActive && useNavRail) {
                    NavigationRail(
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding(),
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        TOP_LEVEL_DESTINATIONS.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                modifier = Modifier.testTag(dest.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                            )
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentWindowInsets = if (isWorkoutActive) WindowInsets(0, 0, 0, 0) else WindowInsets.safeDrawing,
                    containerColor = MaterialTheme.colorScheme.background,
                    bottomBar = {
                        if (!isWorkoutActive && !useNavRail) {
                            NavigationBar(
                                windowInsets = WindowInsets.navigationBars,
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 4.dp,
                            ) {
                                TOP_LEVEL_DESTINATIONS.forEach { dest ->
                                    val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTopLevel(dest.route) },
                                        modifier = Modifier.testTag(dest.testTag),
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label,
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = dest.label,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        ),
                                    )
                                }
                            }
                        }
                    },
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_TODAY,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        composable(ROUTE_TODAY) {
                            TodayScreen(
                                state = state,
                                onStartWorkout = launchWorkout,
                            )
                        }
                        composable(ROUTE_TRAINING_LOG) {
                            TrainingLogScreen(
                                state = state,
                                onToggleSessionAdherence = mainViewModel::toggleSessionAdherence,
                                onUpdateWeeklyObservation = mainViewModel::updateWeeklyObservation,
                                onUpdateExerciseLog = mainViewModel::updateExerciseLog,
                                onStartWorkout = launchWorkout,
                            )
                        }
                        composable(ROUTE_GUIDE) {
                            GuideAnalyticsScreen(
                                state = state,
                                onEquipmentCheckedChange = mainViewModel::setEquipmentChecked,
                            )
                        }
                        composable(ROUTE_PROFILE) {
                            ProfileScreen(
                                state = state,
                                onUpsertMeasurement = mainViewModel::upsertBodyMeasurement,
                                onDeleteMeasurement = mainViewModel::deleteBodyMeasurement,
                                onToggleDarkTheme = { enabled ->
                                    mainViewModel.updateThemePreferences(darkTheme = enabled)
                                    onDarkThemeChanged(enabled)
                                },
                                onToggleDynamicColor = { enabled ->
                                    mainViewModel.updateThemePreferences(dynamicColor = enabled)
                                },
                                onBuildBackupJson = { mainViewModel.buildBackupJson() },
                                onBuildBackupCsv = { mainViewModel.buildBackupCsv() },
                            )
                        }
                        composable(
                            route = ROUTE_ACTIVE_WORKOUT,
                            arguments = listOf(
                                navArgument("week") { type = NavType.IntType },
                                navArgument("session") { type = NavType.StringType },
                            ),
                        ) { entry ->
                            val week = entry.arguments?.getInt("week") ?: 3
                            val sessionCode = entry.arguments?.getString("session") ?: SessionType.LOWER_B.code
                            ActiveWorkoutScreen(
                                repository = mainViewModel.repository,
                                weekNumber = week,
                                sessionType = SessionType.fromCode(sessionCode),
                                onExit = { navController.popBackStack() },
                            )
                        }
                    }
                }
            }
        }
    }
}
