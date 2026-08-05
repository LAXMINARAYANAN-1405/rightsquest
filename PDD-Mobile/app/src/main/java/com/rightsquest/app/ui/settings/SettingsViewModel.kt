package com.rightsquest.app.ui.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rightsquest.app.data.local.UserPreferencesStore
import com.rightsquest.app.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val preferredLanguage: String = "en",
    val darkMode: Boolean? = null,
    val userName: String = "",
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferences: UserPreferencesStore,
    private val authRepository: AuthRepository,
) : ViewModel() {
    val uiState: StateFlow<SettingsUiState> = combine(
        preferences.preferredLanguage,
        preferences.darkModeEnabled,
        preferences.userName,
    ) { lang, dark, name ->
        SettingsUiState(preferredLanguage = lang, darkMode = dark, userName = name)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun setLanguage(code: String) {
        viewModelScope.launch {
            preferences.setPreferredLanguage(code)
            AppCompatDelegate.setApplicationLocales(
                LocaleListCompat.forLanguageTags(code),
            )
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { preferences.setDarkMode(enabled) }
    }

    fun signOut(onSignedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.signOut()
            preferences.setLoggedIn(false)
            onSignedOut()
        }
    }
}
