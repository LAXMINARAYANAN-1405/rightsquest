package com.rightsquest.app.data.repository

import com.rightsquest.app.data.local.dao.LearningAnalyticsDao
import com.rightsquest.app.data.local.entity.LearningAnalyticsEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AnalyticsRepository @Inject constructor(
    private val analyticsDao: LearningAnalyticsDao
) {
    suspend fun logEvent(event: LearningAnalyticsEntity) {
        analyticsDao.insert(event)
    }

    suspend fun logWrongChoice(userId: String, scenarioId: String, categoryId: String, choiceId: String) {
        logEvent(
            LearningAnalyticsEntity(
                userId = userId,
                scenarioId = scenarioId,
                categoryId = categoryId,
                eventType = "WRONG_CHOICE",
                choiceId = choiceId
            )
        )
    }

    suspend fun logLossOutcome(userId: String, scenarioId: String, categoryId: String) {
        logEvent(
            LearningAnalyticsEntity(
                userId = userId,
                scenarioId = scenarioId,
                categoryId = categoryId,
                eventType = "LOSS_OUTCOME"
            )
        )
    }

    suspend fun logScenarioCompletion(userId: String, scenarioId: String, categoryId: String, retryCount: Int, completionTimeMs: Long) {
        logEvent(
            LearningAnalyticsEntity(
                userId = userId,
                scenarioId = scenarioId,
                categoryId = categoryId,
                eventType = "SCENARIO_COMPLETED",
                retryCount = retryCount,
                completionTimeMs = completionTimeMs
            )
        )
    }

    fun observeAllEvents(userId: String): Flow<List<LearningAnalyticsEntity>> =
        analyticsDao.getEventsForUser(userId)

    suspend fun clearAnalytics(userId: String) {
        analyticsDao.deleteEventsForUser(userId)
    }
}
