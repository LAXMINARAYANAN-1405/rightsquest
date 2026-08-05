package com.rightsquest.app.ui.module

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rightsquest.app.data.local.UserPreferencesStore
import com.rightsquest.app.data.local.entity.ChoiceEntity
import com.rightsquest.app.data.local.entity.ScenarioEntity
import com.rightsquest.app.data.local.entity.ScenarioStageEntity
import com.rightsquest.app.data.local.entity.SummaryDataEntity
import com.rightsquest.app.data.local.model.ScenarioFullData
import com.rightsquest.app.data.local.model.StageWithChoices
import com.rightsquest.app.data.model.LegalRank
import com.rightsquest.app.data.model.OutcomeType
import com.rightsquest.app.data.model.ScenarioStageType
import com.rightsquest.app.data.repository.ProgressManager
import com.rightsquest.app.data.repository.ProgressRepository
import com.rightsquest.app.data.repository.ScenarioRepository
import com.rightsquest.app.data.repository.AnalyticsRepository
import com.rightsquest.app.navigation.ScenarioNavigationEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@HiltViewModel
class ScenarioPlayerViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val scenarioRepository: ScenarioRepository,
    private val progressRepository: ProgressRepository,
    private val progressManager: ProgressManager,
    private val analyticsRepository: AnalyticsRepository,
    private val preferencesStore: UserPreferencesStore,
    private val firebaseAuth: com.google.firebase.auth.FirebaseAuth
) : ViewModel() {

    private val _scenarioId = MutableStateFlow<String?>(savedStateHandle.get<String>("scenarioId"))
    val scenarioId: StateFlow<String?> = _scenarioId.asStateFlow()

    data class SessionState(
        val currentStageId: String? = null,
        val selectedChoiceId: String? = null,
        val exploredChoices: Set<String> = emptySet(),
        val visitedOutcomes: Set<String> = emptySet(),
        val isCompleted: Boolean = false,
        val isSummarySaved: Boolean = false,
        val retryCount: Int = 0,
        val sessionStartTime: Long = 0L,
        val showCompletedPage: Boolean = false
    )

    private val _sessionState = MutableStateFlow(SessionState())
    val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

    private val _errorState = MutableStateFlow<String?>(null)
    private val _navigationEvents = MutableSharedFlow<ScenarioNavigationEvent>()
    val navigationEvents: SharedFlow<ScenarioNavigationEvent> = _navigationEvents.asSharedFlow()

    val preferredLanguage: StateFlow<String> = preferencesStore.preferredLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "en")

    private data class UserStats(
        val recommendedScenario: ScenarioEntity?,
        val rank: LegalRank,
        val totalXp: Int
    )

    private data class SessionAndError(
        val session: SessionState,
        val errorMsg: String?
    )

    val uiState: StateFlow<ScenarioUiState> = _scenarioId
        .flatMapLatest { id ->
            if (id == null) {
                flowOf(ScenarioUiState.Error("No Scenario ID specified"))
            } else {
                val userId = getUserId()
                val recommendedScenarioFlow = progressManager.observeRecommendedNextScenario(userId)
                val rankFlow = progressManager.observeLegalRank(userId)
                val savedSummaryFlow = progressRepository.observeSavedSummary(userId, id)
                val userStatsEntityFlow = progressRepository.observeUserStats(userId)
                
                val userStatsFlow = combine(recommendedScenarioFlow, rankFlow, userStatsEntityFlow) { rec, rk, stats ->
                    UserStats(rec, rk, stats?.xp ?: 0)
                }
                
                val sessionAndErrorFlow = combine(_sessionState, _errorState) { sess, err ->
                    SessionAndError(sess, err)
                }

                combine(
                    scenarioRepository.observeScenarioFullData(id),
                    sessionAndErrorFlow,
                    savedSummaryFlow,
                    userStatsFlow
                ) { fullData, sessionAndError, savedSummary, userStats ->
                    val session = sessionAndError.session
                    val errorMsg = sessionAndError.errorMsg
                    val recommendedScenario = userStats.recommendedScenario
                    val rank = userStats.rank

                    if (errorMsg != null) {
                        ScenarioUiState.Error(errorMsg)
                    } else if (fullData == null) {
                        ScenarioUiState.Error("Scenario not found in local library")
                    } else {
                        // Initialize session start time if needed
                        if (session.sessionStartTime == 0L) {
                            _sessionState.update { it.copy(sessionStartTime = System.currentTimeMillis()) }
                        }

                        if (session.showCompletedPage) {
                            ScenarioUiState.Completed(
                                scenario = fullData.scenario,
                                xpEarned = 100,
                                newTotalXp = userStats.totalXp,
                                isSummarySaved = savedSummary != null || session.isSummarySaved,
                                nextRecommendedScenario = recommendedScenario,
                                isNewRankUnlocked = rank.level > 1 && rank.percentage % 20 == 0,
                                newRankTitle = rank.titleEn
                            )
                        } else {
                            val currentStageId = session.currentStageId ?: "$id-start"
                            val stagesMap = fullData.stages.associateBy { it.stage.stageId }
                            val currentStageWithChoices = stagesMap[currentStageId]

                            if (currentStageWithChoices == null) {
                                val startStage = fullData.stages.firstOrNull { it.stage.localStageId == "start" }
                                    ?: fullData.stages.firstOrNull()

                                if (startStage != null) {
                                    _sessionState.update { it.copy(currentStageId = startStage.stage.stageId) }
                                    mapToUiState(fullData, startStage, session, savedSummary != null)
                                } else {
                                    ScenarioUiState.Error("Missing scenario stages graph configuration")
                                }
                            } else {
                                mapToUiState(fullData, currentStageWithChoices, session, savedSummary != null)
                            }
                        }
                    }
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ScenarioUiState.Loading
        )


    private fun mapToUiState(
        fullData: ScenarioFullData,
        stageWithChoices: StageWithChoices,
        session: SessionState,
        isSummarySavedInDb: Boolean
    ): ScenarioUiState {
        val stage = stageWithChoices.stage
        val choices = stageWithChoices.choices
        
        // Total steps includes Context and Outcome stages
        val totalSteps = fullData.stages.count { it.stage.type != ScenarioStageType.SUMMARY }
        val currentStep = minOf(session.visitedOutcomes.size + 1, totalSteps)

        return when (stage.type) {
            ScenarioStageType.CONTEXT -> {
                ScenarioUiState.ContextStage(
                    scenario = fullData.scenario,
                    stage = stage,
                    choices = choices,
                    selectedChoiceId = session.selectedChoiceId,
                    exploredChoices = session.exploredChoices,
                    currentStep = currentStep,
                    totalSteps = totalSteps
                )
            }
            ScenarioStageType.OUTCOME -> {
                ScenarioUiState.OutcomeStage(
                    scenario = fullData.scenario,
                    stage = stage,
                    outcomeType = stage.outcomeType ?: OutcomeType.SUCCESS,
                    exploredChoices = session.exploredChoices,
                    currentStep = currentStep,
                    totalSteps = totalSteps
                )
            }
            ScenarioStageType.SUMMARY -> {
                val summary = fullData.summary ?: SummaryDataEntity(
                    scenarioId = fullData.scenario.id,
                    situationEn = stage.textEn,
                    situationTa = stage.textTa,
                    meaningEn = null,
                    meaningTa = null,
                    actionsEn = emptyList(),
                    actionsTa = emptyList(),
                    documentsEn = emptyList(),
                    documentsTa = emptyList()
                )
                ScenarioUiState.SummaryStage(
                    scenario = fullData.scenario,
                    summary = summary,
                    isSaved = isSummarySavedInDb || session.isSummarySaved,
                    scoreText = "Attempts taken: ${session.retryCount + 1}"
                )
            }
        }
    }

    /**
     * Set/programmatically load a scenario ID.
     */
    fun loadScenario(id: String) {
        _scenarioId.value = id
        restart()
    }

    /**
     * Select a specific choice ID within Context stage.
     */
    fun selectChoice(choiceId: String) {
        if (_sessionState.value.isCompleted && !_sessionState.value.showCompletedPage) {
            // Completion freezes state
            return
        }
        _sessionState.update { it.copy(selectedChoiceId = choiceId) }
    }

    /**
     * Submit selected choice to branch/progress state machine.
     */
    fun submitChoice() {
        val id = _scenarioId.value ?: return
        val session = _sessionState.value
        val choiceId = session.selectedChoiceId ?: return

        viewModelScope.launch {
            val fullData = scenarioRepository.observeScenarioFullData(id).firstOrNull() ?: return@launch
            val stagesMap = fullData.stages.associateBy { it.stage.stageId }
            val currentStageId = session.currentStageId ?: "$id-start"
            val currentStage = stagesMap[currentStageId] ?: return@launch
            val choice = currentStage.choices.firstOrNull { it.choiceId == choiceId } ?: return@launch

            val updatedExplored = session.exploredChoices + choiceId
            val targetStageLocalId = choice.nextStageId
            val targetStageId = "$id-$targetStageLocalId"

            if (!stagesMap.containsKey(targetStageId)) {
                _sessionState.update {
                    it.copy(
                        exploredChoices = updatedExplored,
                        selectedChoiceId = null
                    )
                }
                _errorState.value = "Broken branch: Target stage '$targetStageLocalId' was not found"
                return@launch
            }

            val targetStageWithChoices = stagesMap[targetStageId]!!
            val targetStage = targetStageWithChoices.stage
            val updatedVisitedOutcomes = session.visitedOutcomes + targetStageId

            var isScenarioCompleted = session.isCompleted
            if (targetStage.type == ScenarioStageType.OUTCOME) {
                if (targetStage.outcomeType == OutcomeType.SUCCESS) {
                    isScenarioCompleted = true
                    progressRepository.completeScenario(getUserId(), id, fullData.scenario.categoryId)
                } else if (targetStage.outcomeType == OutcomeType.LOSS) {
                    analyticsRepository.logLossOutcome(getUserId(), id, fullData.scenario.categoryId)
                    analyticsRepository.logWrongChoice(getUserId(), id, fullData.scenario.categoryId, choiceId)
                } else if (targetStage.outcomeType == OutcomeType.WARNING) {
                    analyticsRepository.logWrongChoice(getUserId(), id, fullData.scenario.categoryId, choiceId)
                }
            }

            _sessionState.update {
                it.copy(
                    currentStageId = targetStageId,
                    selectedChoiceId = null,
                    exploredChoices = updatedExplored,
                    visitedOutcomes = updatedVisitedOutcomes,
                    isCompleted = isScenarioCompleted
                )
            }
        }
    }

    /**
     * Continues from current Outcome stage. SUCCESS goes to summary, WARNING/LOSS goes to retry loop.
     */
    fun continueFromOutcome() {
        val id = _scenarioId.value ?: return
        val session = _sessionState.value
        viewModelScope.launch {
            val fullData = scenarioRepository.observeScenarioFullData(id).firstOrNull() ?: return@launch
            val stagesMap = fullData.stages.associateBy { it.stage.stageId }
            val currentStageId = session.currentStageId ?: return@launch
            val currentStage = stagesMap[currentStageId]?.stage ?: return@launch

            if (currentStage.type == ScenarioStageType.OUTCOME) {
                if (currentStage.outcomeType == OutcomeType.SUCCESS) {
                    val summaryStage = fullData.stages.firstOrNull { it.stage.type == ScenarioStageType.SUMMARY }
                    if (summaryStage != null) {
                        _sessionState.update {
                            it.copy(currentStageId = summaryStage.stage.stageId)
                        }
                        _navigationEvents.emit(ScenarioNavigationEvent.OpenSummary(id))
                    } else {
                        completeScenario()
                    }
                } else {
                    retry()
                }
            }
        }
    }

    /**
     * Return to context starting stage and retain explored choices.
     */
    fun retry() {
        val id = _scenarioId.value ?: return
        _sessionState.update {
            it.copy(
                currentStageId = "$id-start",
                selectedChoiceId = null,
                retryCount = it.retryCount + 1
            )
        }
        viewModelScope.launch {
            _navigationEvents.emit(ScenarioNavigationEvent.RetryScenario(id))
        }
    }

    /**
     * Completely resets player session state.
     */
    fun restart() {
        val id = _scenarioId.value ?: return
        _sessionState.value = SessionState(
            currentStageId = "$id-start",
            sessionStartTime = System.currentTimeMillis()
        )
        _errorState.value = null
        viewModelScope.launch {
            _navigationEvents.emit(ScenarioNavigationEvent.RestartScenario(id))
        }
    }

    /**
     * Save the recap summary to user's library.
     */
    fun saveSummary() {
        val id = _scenarioId.value ?: return
        viewModelScope.launch {
            progressRepository.saveSummary(getUserId(), id, OutcomeType.SUCCESS)
            _sessionState.update { it.copy(isSummarySaved = true) }
            _navigationEvents.emit(ScenarioNavigationEvent.SaveSummary(id))
        }
    }

    /**
     * Finalize scenario. Displays XP earned and recommends next course.
     */
    fun completeScenario() {
        val id = _scenarioId.value ?: return
        viewModelScope.launch {
            val fullData = scenarioRepository.observeScenarioFullData(id).firstOrNull() ?: return@launch
            val categoryId = fullData.scenario.categoryId
            val userId = getUserId()

            // Safe double-insert completion
            val session = _sessionState.value
            progressRepository.completeScenario(
                userId = userId,
                scenarioId = id,
                categoryId = categoryId,
                exploredChoicesCount = session.exploredChoices.size,
                retryCount = session.retryCount
            )

            val completionTimeMs = System.currentTimeMillis() - session.sessionStartTime
            analyticsRepository.logScenarioCompletion(
                userId = userId,
                scenarioId = id,
                categoryId = categoryId,
                retryCount = session.retryCount,
                completionTimeMs = completionTimeMs
            )

            _sessionState.update {
                it.copy(
                    isCompleted = true,
                    showCompletedPage = true
                )
            }
            _navigationEvents.emit(ScenarioNavigationEvent.FinishScenario(id))
        }
    }

    /**
     * Clear finished screen state and return back to Law/Category lists.
     */
    fun finishScenario() {
        val id = _scenarioId.value ?: return
        viewModelScope.launch {
            val fullData = scenarioRepository.observeScenarioFullData(id).firstOrNull() ?: return@launch
            _navigationEvents.emit(ScenarioNavigationEvent.ReturnToLawDetail(fullData.scenario.categoryId))
        }
    }

    private fun getUserId(): String {
        return firebaseAuth.currentUser?.uid ?: "local_user"
    }
}
