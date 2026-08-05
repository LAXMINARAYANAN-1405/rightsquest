package com.rightsquest.app.ui.splash

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rightsquest.app.data.local.UserPreferencesStore
import com.rightsquest.app.data.local.seed.DatabaseVerifier
import com.rightsquest.app.data.repository.ScenarioRepository
import com.rightsquest.app.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SplashDestination(
    val route: String,
)

@HiltViewModel
class SplashViewModel @Inject constructor(
    application: Application,
    private val preferences: UserPreferencesStore,
    private val scenarioRepository: ScenarioRepository,
    private val databaseVerifier: DatabaseVerifier,
) : AndroidViewModel(application) {
    private val _destination = MutableStateFlow<SplashDestination?>(null)
    val destination: StateFlow<SplashDestination?> = _destination.asStateFlow()

    init {
        viewModelScope.launch {
            val startMs = System.currentTimeMillis()

            val onboardingDone = async {
                // Legacy placeholder seeding removed
                // moduleRepository.seedPreviewModulesIfEmpty() 
                
                // Asset-based seeding pipeline
                scenarioRepository.seedIfEmpty(getApplication()) 
                databaseVerifier.verifyDatabase()

                preferences.onboardingComplete.first()
            }

            val isReturningUser = onboardingDone.await()
            val elapsed = System.currentTimeMillis() - startMs
            val remaining = (MIN_DISPLAY_MS - elapsed).coerceAtLeast(0)
            delay(remaining)

            val route = if (isReturningUser) {
                Screen.Main.route
            } else {
                Screen.OnboardingLanguage.route
            }
            _destination.value = SplashDestination(route)
        }
    }

    companion object {
        /** Frontend PRD Screen 01 — minimum 2200ms display time */
        private const val MIN_DISPLAY_MS = 2200L
    }
}
