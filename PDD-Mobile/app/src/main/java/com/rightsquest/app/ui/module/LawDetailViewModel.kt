package com.rightsquest.app.ui.module

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rightsquest.app.data.local.UserPreferencesStore
import com.rightsquest.app.data.local.entity.LawCategoryEntity
import com.rightsquest.app.data.local.entity.ScenarioEntity
import com.rightsquest.app.data.repository.LearnRepository
import com.rightsquest.app.data.repository.ProgressManager
import com.rightsquest.app.data.repository.ProgressRepository
import com.rightsquest.app.data.repository.ScenarioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LawDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val learnRepository: LearnRepository,
    private val scenarioRepository: ScenarioRepository,
    private val progressRepository: ProgressRepository,
    private val progressManager: ProgressManager,
    private val preferencesStore: UserPreferencesStore,
    private val firebaseAuth: com.google.firebase.auth.FirebaseAuth
) : ViewModel() {

    val moduleId: String = savedStateHandle.get<String>("moduleId")
        ?: throw IllegalArgumentException("Module/Law ID is required")

    val preferredLanguage: StateFlow<String> = preferencesStore.preferredLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "en")

    data class LawDetailUiState(
        val category: LawCategoryEntity? = null,
        val scenarios: List<ScenarioEntity> = emptyList(),
        val completedScenarioIds: Set<String> = emptySet(),
        val completionPercentage: Int = 0,
        val isLoading: Boolean = true,
        val error: String? = null
    )

    private val _uiState = MutableStateFlow(LawDetailUiState())
    val uiState: StateFlow<LawDetailUiState> = _uiState.asStateFlow()

    init {
        val userId = firebaseAuth.currentUser?.uid ?: "local_user"
        viewModelScope.launch {
            combine(
                learnRepository.observeCategory(moduleId),
                scenarioRepository.observeScenariosByCategory(moduleId),
                progressRepository.observeCompletedScenarioIds(userId),
                progressManager.observeCategoryCompletionPercentages(userId)
            ) { category, scenarios, completedIds, categoryPercentages ->
                val completionPct = categoryPercentages[moduleId] ?: 0
                
                // Keep progress percentage bounded between 0 and 100
                val boundedPct = completionPct.coerceIn(0, 100)

                LawDetailUiState(
                    category = category,
                    scenarios = scenarios,
                    completedScenarioIds = completedIds.toSet(),
                    completionPercentage = boundedPct,
                    isLoading = false
                )
            }
            .catch { e ->
                _uiState.update { it.copy(isLoading = false, error = e.localizedMessage) }
            }
            .collect { state ->
                _uiState.value = state
            }
        }
    }
}
