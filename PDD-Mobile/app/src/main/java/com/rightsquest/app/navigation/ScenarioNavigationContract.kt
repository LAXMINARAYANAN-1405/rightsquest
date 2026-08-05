package com.rightsquest.app.navigation

sealed interface ScenarioNavigationEvent {
    data class RetryScenario(val scenarioId: String) : ScenarioNavigationEvent
    data class RestartScenario(val scenarioId: String) : ScenarioNavigationEvent
    data class OpenSummary(val scenarioId: String) : ScenarioNavigationEvent
    data class FinishScenario(val scenarioId: String) : ScenarioNavigationEvent
    data class OpenNextScenario(val nextScenarioId: String) : ScenarioNavigationEvent
    data class ReturnToLawDetail(val categoryId: String) : ScenarioNavigationEvent
    data class SaveSummary(val scenarioId: String) : ScenarioNavigationEvent
}
