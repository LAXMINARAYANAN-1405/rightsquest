package com.rightsquest.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rightsquest.app.data.local.UserPreferencesStore
import com.rightsquest.app.navigation.RightsQuestNavHost
import com.rightsquest.app.ui.theme.RightsQuestTheme

@Composable
fun RightsQuestApp(preferences: UserPreferencesStore) {
    val darkPref by preferences.darkModeEnabled.collectAsStateWithLifecycle(null)
    val darkTheme = darkPref ?: isSystemInDarkTheme()

    RightsQuestTheme(darkTheme = darkTheme) {
        RightsQuestNavHost(preferences = preferences)
    }
}
