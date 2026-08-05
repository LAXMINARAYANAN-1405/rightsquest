package com.rightsquest.app.navigation

import androidx.annotation.StringRes
import com.rightsquest.app.R

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object OnboardingLanguage : Screen("onboarding/language")
    data object OnboardingGoals : Screen("onboarding/goals")
    data object Welcome : Screen("welcome")
    data object OnboardingGraph : Screen("onboarding")
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object ForgotPassword : Screen("forgot_password")
    data object ProfileSetup : Screen("profile_setup")
    data object Main : Screen("main")
    data object ModuleDetail : Screen("module/{moduleId}") {
        fun createRoute(moduleId: String) = "module/$moduleId"
    }
    data object ArticleDetail : Screen("library/{articleId}") {
        fun createRoute(articleId: String) = "library/$articleId"
    }
    data object ScenarioPlayer : Screen("scenario/{scenarioId}") {
        fun createRoute(scenarioId: String) = "scenario/$scenarioId"
    }
}

enum class BottomNavItem(
    val route: String,
    @StringRes val labelRes: Int,
) {
    Home("main/home", R.string.nav_home),
    Learn("main/learn", R.string.nav_learn),
    Library("main/library", R.string.nav_library),
    Progress("main/progress", R.string.nav_progress),
    Settings("main/settings", R.string.nav_settings),
}
