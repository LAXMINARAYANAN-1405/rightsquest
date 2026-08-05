package com.rightsquest.app.navigation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.rightsquest.app.ui.components.RightsQuestBottomBar
import com.rightsquest.app.ui.home.HomeScreen
import com.rightsquest.app.ui.library.LibraryScreen
import com.rightsquest.app.ui.module.ModuleListScreen
import com.rightsquest.app.ui.progress.ProgressScreen
import com.rightsquest.app.ui.settings.SettingsScreen

@Composable
fun MainNavHost(
    preferredLanguage: String,
    darkMode: Boolean?,
    onDarkModeChange: (Boolean) -> Unit,
    onSignedOut: () -> Unit,
    onNavigateToRoute: (String) -> Unit,
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val isDark = darkMode ?: isSystemInDarkTheme()

    Scaffold(
        bottomBar = {
            RightsQuestBottomBar(
                currentRoute = currentRoute,
                onNavigate = { item ->
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
            )
        },
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.Home.route,
            modifier = Modifier.padding(paddingValues),
        ) {
            composable(BottomNavItem.Home.route) {
                HomeScreen(
                    preferredLanguage = preferredLanguage,
                    onNavigateToTab = { item ->
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavigateToScenario = { scenarioId ->
                        onNavigateToRoute(Screen.ScenarioPlayer.createRoute(scenarioId))
                    }
                )
            }
            composable(BottomNavItem.Learn.route) {
                ModuleListScreen(
                    preferredLanguage = preferredLanguage,
                    onNavigateToDetail = { moduleId ->
                        onNavigateToRoute(Screen.ModuleDetail.createRoute(moduleId))
                    }
                )
            }
            composable(BottomNavItem.Library.route) {
                LibraryScreen()
            }
            composable(BottomNavItem.Progress.route) {
                ProgressScreen()
            }
            composable(BottomNavItem.Settings.route) {
                SettingsScreen(
                    isDarkTheme = isDark,
                    onDarkThemeChange = onDarkModeChange,
                    onSignedOut = onSignedOut,
                )
            }
        }
    }
}
