package com.rightsquest.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.rightsquest.app.data.local.UserPreferencesStore
import com.rightsquest.app.ui.auth.*
import com.rightsquest.app.ui.module.LawDetailScreen
import com.rightsquest.app.ui.module.ScenarioPlayerScreen
import com.rightsquest.app.ui.onboarding.GoalsSelectionScreen
import com.rightsquest.app.ui.onboarding.LanguageSelectionScreen
import com.rightsquest.app.ui.onboarding.WelcomeScreen
import com.rightsquest.app.ui.splash.SplashScreen

@Composable
fun RightsQuestNavHost(preferences: UserPreferencesStore) {
    val navController = rememberNavController()
    val preferredLanguage by preferences.preferredLanguage.collectAsStateWithLifecycle("en")
    val storedDarkMode by preferences.darkModeEnabled.collectAsStateWithLifecycle(null)
    var darkModeOverride by rememberSaveable { mutableStateOf<Boolean?>(null) }
    val darkMode = darkModeOverride ?: storedDarkMode

    NavHost(navController = navController, startDestination = Screen.Splash.route) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
            )
        }

        onboardingGraph(navController)

        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateRegister = { navController.navigate(Screen.Register.route) },
                onNavigateForgotPassword = { navController.navigate(Screen.ForgotPassword.route) }
            )
        }

        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Screen.ProfileSetup.route)
                },
                onNavigateLogin = { navController.popBackStack() },
            )
        }

        composable(Screen.ProfileSetup.route) {
            ProfileSetupScreen(
                onComplete = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Main.route) {
            MainNavHost(
                preferredLanguage = preferredLanguage,
                darkMode = darkMode,
                onDarkModeChange = { darkModeOverride = it },
                onSignedOut = {
                    navController.navigate(Screen.Welcome.route) {
                        popUpTo(Screen.Main.route) { inclusive = true }
                    }
                },
                onNavigateToRoute = { route ->
                    navController.navigate(route)
                }
            )
        }

        composable(
            route = Screen.ModuleDetail.route,
            enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(400)) + fadeIn() },
            exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(400)) + fadeOut() },
            popEnterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(400)) + fadeIn() },
            popExitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(400)) + fadeOut() }
        ) { backStackEntry ->
            val moduleId = backStackEntry.arguments?.getString("moduleId") ?: ""
            LawDetailScreen(
                onBack = { navController.popBackStack() },
                onNavigateToScenario = { scenarioId ->
                    navController.navigate(Screen.ScenarioPlayer.createRoute(scenarioId))
                }
            )
        }

        composable(
            route = Screen.ScenarioPlayer.route,
            enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Up, tween(450)) + fadeIn() },
            exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Down, tween(450)) + fadeOut() },
            popEnterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Up, tween(450)) + fadeIn() },
            popExitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Down, tween(450)) + fadeOut() }
        ) { backStackEntry ->
            val scenarioId = backStackEntry.arguments?.getString("scenarioId") ?: ""
            ScenarioPlayerScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToScenario = { targetId ->
                    // To proceed immediately to recommended next scenario, pop active player and start new
                    navController.navigate(Screen.ScenarioPlayer.createRoute(targetId)) {
                        popUpTo(Screen.ScenarioPlayer.route) { inclusive = true }
                    }
                },
                onReturnToLawDetail = { categoryId ->
                    // Safely route back to Law Detail Screen
                    navController.popBackStack(Screen.ModuleDetail.route, inclusive = false)
                }
            )
        }
    }
}

private fun NavGraphBuilder.onboardingGraph(navController: androidx.navigation.NavHostController) {
    navigation(
        route = Screen.OnboardingGraph.route,
        startDestination = Screen.OnboardingLanguage.route,
    ) {
        composable(
            route = Screen.OnboardingLanguage.route,
            enterTransition = { onboardingForwardEnter() },
            exitTransition = { onboardingForwardExit() },
            popEnterTransition = { onboardingBackEnter() },
            popExitTransition = { onboardingBackExit() },
        ) {
            LanguageSelectionScreen(
                onContinue = {
                    navController.navigate(Screen.OnboardingGoals.route)
                },
            )
        }
        composable(
            route = Screen.OnboardingGoals.route,
            enterTransition = { onboardingForwardEnter() },
            exitTransition = { onboardingForwardExit() },
            popEnterTransition = { onboardingBackEnter() },
            popExitTransition = { onboardingBackExit() },
        ) {
            GoalsSelectionScreen(
                onBack = { navController.popBackStack() },
                onComplete = {
                    navController.navigate(Screen.Welcome.route) {
                        popUpTo(Screen.OnboardingGoals.route) { inclusive = true }
                    }
                },
            )
        }
        composable(
            route = Screen.Welcome.route,
            enterTransition = { onboardingForwardEnter() },
            exitTransition = { onboardingForwardExit() },
            popEnterTransition = { onboardingBackEnter() },
            popExitTransition = { onboardingBackExit() },
        ) {
            WelcomeScreen(
                onCreateAccount = { navController.navigate(Screen.Register.route) },
                onLogin = { navController.navigate(Screen.Login.route) },
                onContinueAsGuest = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.OnboardingGraph.route) { inclusive = true }
                    }
                },
            )
        }
    }
}
