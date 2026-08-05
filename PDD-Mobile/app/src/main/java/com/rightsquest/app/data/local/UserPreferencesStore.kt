package com.rightsquest.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "rightsquest_prefs")

@Singleton
class UserPreferencesStore @Inject constructor(
    @ApplicationContext private val context: Context,
    private val syncQueueManager: com.rightsquest.app.data.local.sync.SyncQueueManager
) {
    val onboardingComplete: Flow<Boolean> =
        context.dataStore.data.map { it[KEY_ONBOARDING_COMPLETE] ?: false }

    val preferredLanguage: Flow<String> =
        context.dataStore.data.map { it[KEY_LANGUAGE] ?: "en" }

    val learningGoals: Flow<String> =
        context.dataStore.data.map { it[KEY_LEARNING_GOALS] ?: "" }

    val isLoggedIn: Flow<Boolean> =
        context.dataStore.data.map { it[KEY_LOGGED_IN] ?: false }

    val isGuest: Flow<Boolean> =
        context.dataStore.data.map { it[KEY_GUEST] ?: false }

    val userName: Flow<String> =
        context.dataStore.data.map { it[KEY_USER_NAME] ?: "" }

    val darkModeEnabled: Flow<Boolean?> =
        context.dataStore.data.map { prefs ->
            if (prefs.contains(KEY_DARK_MODE)) prefs[KEY_DARK_MODE] else null
        }

    suspend fun setOnboardingComplete(complete: Boolean) {
        context.dataStore.edit { it[KEY_ONBOARDING_COMPLETE] = complete }
    }

    suspend fun setPreferredLanguage(language: String, userId: String = "local_user") {
        context.dataStore.edit { it[KEY_LANGUAGE] = language }
        syncQueueManager.enqueue(
            userId = userId,
            operationType = com.rightsquest.app.data.local.model.SyncOperationType.UPDATE,
            entityType = com.rightsquest.app.data.local.model.SyncEntityType.SETTINGS,
            entityId = "settings",
            payloadMap = mapOf(
                "preferredLanguage" to language,
                "lastUpdated" to System.currentTimeMillis()
            )
        )
    }

    suspend fun setLearningGoals(goals: String, userId: String = "local_user") {
        context.dataStore.edit { it[KEY_LEARNING_GOALS] = goals }
        syncQueueManager.enqueue(
            userId = userId,
            operationType = com.rightsquest.app.data.local.model.SyncOperationType.UPDATE,
            entityType = com.rightsquest.app.data.local.model.SyncEntityType.SETTINGS,
            entityId = "settings",
            payloadMap = mapOf(
                "learningGoals" to goals,
                "lastUpdated" to System.currentTimeMillis()
            )
        )
    }

    suspend fun setLoggedIn(loggedIn: Boolean, name: String = "") {
        context.dataStore.edit {
            it[KEY_LOGGED_IN] = loggedIn
            if (loggedIn) it[KEY_GUEST] = false
            if (name.isNotBlank()) it[KEY_USER_NAME] = name
        }
    }

    suspend fun setGuestMode(isGuest: Boolean) {
        context.dataStore.edit {
            it[KEY_GUEST] = isGuest
            if (isGuest) it[KEY_LOGGED_IN] = false
        }
    }

    suspend fun setDarkMode(enabled: Boolean?, userId: String = "local_user") {
        context.dataStore.edit {
            if (enabled != null) {
                it[KEY_DARK_MODE] = enabled
            } else {
                it.remove(KEY_DARK_MODE)
            }
        }
        syncQueueManager.enqueue(
            userId = userId,
            operationType = com.rightsquest.app.data.local.model.SyncOperationType.UPDATE,
            entityType = com.rightsquest.app.data.local.model.SyncEntityType.SETTINGS,
            entityId = "settings",
            payloadMap = mapOf(
                "darkMode" to enabled,
                "lastUpdated" to System.currentTimeMillis()
            )
        )
    }

    companion object {
        private val KEY_ONBOARDING_COMPLETE = booleanPreferencesKey("onboarding_complete")
        private val KEY_LANGUAGE = stringPreferencesKey("preferred_language")
        private val KEY_LEARNING_GOALS = stringPreferencesKey("learning_goals")
        private val KEY_LOGGED_IN = booleanPreferencesKey("logged_in")
        private val KEY_GUEST = booleanPreferencesKey("is_guest")
        private val KEY_USER_NAME = stringPreferencesKey("user_name")
        private val KEY_DARK_MODE = booleanPreferencesKey("dark_mode")
    }
}
