package com.rightsquest.app.data.repository

import com.rightsquest.app.data.local.entity.ScenarioEntity
import com.rightsquest.app.data.model.LegalRank
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProgressManager @Inject constructor(
    private val progressRepository: ProgressRepository,
    private val scenarioRepository: ScenarioRepository,
    private val learnRepository: LearnRepository
) {
    /**
     * Get overall completion percentage.
     */
    fun observeOverallCompletionPercentage(userId: String): Flow<Int> {
        return combine(
            scenarioRepository.observeScenarios(),
            progressRepository.observeCompletedScenarioIds(userId)
        ) { allScenarios, completedIds ->
            if (allScenarios.isEmpty()) 0 else {
                val distinctCompleted = completedIds.distinct().size
                (distinctCompleted * 100) / allScenarios.size
            }
        }
    }

    /**
     * Get per-category completion percentages.
     * Returns a map of categoryId to completion percentage (0-100).
     */
    fun observeCategoryCompletionPercentages(userId: String): Flow<Map<String, Int>> {
        return combine(
            learnRepository.observeCategoriesWithScenarios(),
            progressRepository.observeCompletedScenarioIds(userId)
        ) { categoriesWithScenarios, completedIds ->
            val completedSet = completedIds.toSet()
            categoriesWithScenarios.associate { lawWithScenarios ->
                val categoryId = lawWithScenarios.category.id
                val scenarios = lawWithScenarios.scenarios
                if (scenarios.isEmpty()) {
                    categoryId to 0
                } else {
                    val completedInCategory = scenarios.count { it.id in completedSet }
                    val percentage = (completedInCategory * 100) / scenarios.size
                    categoryId to percentage
                }
            }
        }
    }

    /**
     * Get recommended next scenario.
     * Tries to find the first uncompleted scenario.
     */
    fun observeRecommendedNextScenario(userId: String): Flow<ScenarioEntity?> {
        return combine(
            scenarioRepository.observeScenarios(),
            progressRepository.observeCompletedScenarioIds(userId)
        ) { allScenarios, completedIds ->
            val completedSet = completedIds.toSet()
            // Find the first scenario not completed
            allScenarios.firstOrNull { it.id !in completedSet }
        }
    }

    /**
     * Get recommended next scenario in a specific category.
     */
    fun observeRecommendedNextScenarioInCategory(userId: String, categoryId: String): Flow<ScenarioEntity?> {
        return combine(
            scenarioRepository.observeScenariosByCategory(categoryId),
            progressRepository.observeCompletedScenarioIds(userId)
        ) { categoryScenarios, completedIds ->
            val completedSet = completedIds.toSet()
            categoryScenarios.firstOrNull { it.id !in completedSet }
        }
    }

    /**
     * Map literacy score percentage to rank.
     */
    fun getRankForPercentage(percentage: Int): LegalRank {
        return LegalRank.fromPercentage(percentage)
    }

    /**
     * Get reactive literacy score.
     */
    fun observeLiteracyScore(userId: String): Flow<Int> {
        return progressRepository.observeLiteracyScore(userId)
    }

    /**
     * Get reactive legal rank details.
     */
    fun observeLegalRank(userId: String): Flow<LegalRank> {
        return progressRepository.observeLegalRank(userId)
    }

    /**
     * Dummy placeholder for streak tracking (for future use).
     */
    fun getStreakPlaceholder(userId: String): Flow<Int> {
        return progressRepository.observeCompletedScenarioIds(userId).map {
            // Placeholder: return a dummy streak count (e.g. 3 if user completed any scenario, else 0)
            if (it.isNotEmpty()) 3 else 0
        }
    }
}
