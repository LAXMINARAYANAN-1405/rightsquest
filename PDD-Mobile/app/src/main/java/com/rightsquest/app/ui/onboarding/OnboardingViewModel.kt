package com.rightsquest.app.ui.onboarding

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rightsquest.app.data.local.UserPreferencesStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val preferences: UserPreferencesStore,
) : ViewModel() {
    val preferredLanguage: StateFlow<String> = preferences.preferredLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "en")

    suspend fun loadSavedLanguage(): String? {
        val lang = preferences.preferredLanguage.first()
        return lang.takeIf { it.isNotBlank() }
    }

    fun saveLanguage(code: String, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            preferences.setPreferredLanguage(code)
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(code))
            onSaved()
        }
    }

    fun finishGoalsAndNavigate(
        selectedGoalIds: Set<String>,
        onComplete: () -> Unit,
    ) {
        viewModelScope.launch {
            preferences.setLearningGoals(selectedGoalIds.joinToString(","))
            preferences.setOnboardingComplete(true)
            onComplete()
        }
    }

    fun continueAsGuest(onComplete: () -> Unit) {
        viewModelScope.launch {
            preferences.setGuestMode(true)
            preferences.setLoggedIn(loggedIn = false)
            onComplete()
        }
    }
}
