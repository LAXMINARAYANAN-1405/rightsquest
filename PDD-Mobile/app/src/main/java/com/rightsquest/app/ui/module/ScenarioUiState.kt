package com.rightsquest.app.ui.module

import com.rightsquest.app.data.local.entity.ChoiceEntity
import com.rightsquest.app.data.local.entity.ScenarioEntity
import com.rightsquest.app.data.local.entity.ScenarioStageEntity
import com.rightsquest.app.data.local.entity.SummaryDataEntity
import com.rightsquest.app.data.model.OutcomeType

sealed interface ScenarioUiState {
    object Loading : ScenarioUiState
    
    data class ContextStage(
        val scenario: ScenarioEntity,
        val stage: ScenarioStageEntity,
        val choices: List<ChoiceEntity>,
        val selectedChoiceId: String?,
        val exploredChoices: Set<String>,
        val currentStep: Int,
        val totalSteps: Int
    ) : ScenarioUiState
    
    data class OutcomeStage(
        val scenario: ScenarioEntity,
        val stage: ScenarioStageEntity,
        val outcomeType: OutcomeType,
        val exploredChoices: Set<String>,
        val currentStep: Int,
        val totalSteps: Int
    ) : ScenarioUiState
    
    data class SummaryStage(
        val scenario: ScenarioEntity,
        val summary: SummaryDataEntity,
        val isSaved: Boolean,
        val scoreText: String
    ) : ScenarioUiState
    
    data class Completed(
        val scenario: ScenarioEntity,
        val xpEarned: Int,
        val newTotalXp: Int,
        val isSummarySaved: Boolean,
        val nextRecommendedScenario: ScenarioEntity?,
        val isNewRankUnlocked: Boolean,
        val newRankTitle: String?
    ) : ScenarioUiState
    
    data class Error(val message: String) : ScenarioUiState
}
