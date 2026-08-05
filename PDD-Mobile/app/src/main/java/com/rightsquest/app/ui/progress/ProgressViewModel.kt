package com.rightsquest.app.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rightsquest.app.data.local.UserPreferencesStore
import com.rightsquest.app.data.local.entity.AchievementEntity
import com.rightsquest.app.data.local.entity.RecentActivityEntity
import com.rightsquest.app.data.repository.AchievementManager
import com.rightsquest.app.data.repository.ProgressManager
import com.rightsquest.app.data.repository.ProgressRepository
import com.rightsquest.app.data.repository.AnalyticsRepository
import com.rightsquest.app.data.repository.AdaptiveLearningManager
import com.rightsquest.app.data.repository.AnalyticsInsights
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class ProgressUiState(
    val userName: String = "",
    val totalXP: Int = 0,
    val literacyScore: Int = 0,
    val streak: Int = 0,
    val longestStreak: Int = 0,
    val rankTitleEn: String = "Beginner",
    val rankTitleTa: String = "தொடக்கநிலை",
    val rankLevel: Int = 1,
    val totalCompletedScenarios: Int = 0,
    val completedModulesCount: Int = 0,
    val categoryProgresses: Map<String, Int> = emptyMap(),
    val achievements: List<AchievementEntity> = emptyList(),
    val recentActivities: List<RecentActivityEntity> = emptyList(),
    val insights: AnalyticsInsights? = null
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@HiltViewModel
class ProgressViewModel @Inject constructor(
    preferences: UserPreferencesStore,
    private val progressRepository: ProgressRepository,
    private val progressManager: ProgressManager,
    private val achievementManager: AchievementManager,
    private val analyticsRepository: AnalyticsRepository,
    private val adaptiveLearningManager: AdaptiveLearningManager,
    private val firebaseAuth: FirebaseAuth
) : ViewModel() {

    private fun getUserId(): String {
        return firebaseAuth.currentUser?.uid ?: "local_user"
    }

    val uiState: StateFlow<ProgressUiState> = flow {
        val userId = getUserId()
        emit(userId)
    }.flatMapLatest { userId ->
        val userNameFlow = preferences.userName.map { it.ifBlank { "Learner" } }
        val userStatsFlow = progressRepository.observeUserStats(userId)
        val literacyScoreFlow = progressRepository.observeLiteracyScore(userId)
        val completedScenarioIdsFlow = progressRepository.observeCompletedScenarioIds(userId)
        val categoryProgressesFlow = progressManager.observeCategoryCompletionPercentages(userId)
        val achievementsFlow = progressRepository.observeAchievements(userId)
        val recentActivitiesFlow = progressRepository.observeRecentActivities(userId)
        val analyticsEventsFlow = analyticsRepository.observeAllEvents(userId)
        val insightsFlow = adaptiveLearningManager.observeAnalyticsInsights(userId, analyticsEventsFlow)

        // Group flows into pairs to keep outer combine under 5 elements
        val statsAndLitFlow = combine(userStatsFlow, literacyScoreFlow) { stats, literacy ->
            stats to literacy
        }
        val completionsFlow = combine(completedScenarioIdsFlow, categoryProgressesFlow) { ids, progresses ->
            ids to progresses
        }
        val activitiesAndInsightsFlow = combine(recentActivitiesFlow, insightsFlow) { activities, insights ->
            activities to insights
        }

        combine(
            userNameFlow,
            statsAndLitFlow,
            completionsFlow,
            achievementsFlow,
            activitiesAndInsightsFlow
        ) { name, statsAndLit, completions, achievements, activitiesAndInsights ->
            val (stats, literacy) = statsAndLit
            val (completedIds, categoryProgress) = completions
            val (activities, insights) = activitiesAndInsights
            
            val xp = stats?.xp ?: 0
            val rank = achievementManager.getRankForXp(xp)
            
            val completedScenariosCount = completedIds.distinct().size
            val finishedModulesCount = categoryProgress.values.count { it >= 100 }

            ProgressUiState(
                userName = name,
                totalXP = xp,
                literacyScore = literacy,
                streak = stats?.currentStreak ?: 0,
                longestStreak = stats?.longestStreak ?: 0,
                rankTitleEn = rank.titleEn,
                rankTitleTa = rank.titleTa,
                rankLevel = rank.level,
                totalCompletedScenarios = completedScenariosCount,
                completedModulesCount = finishedModulesCount,
                categoryProgresses = categoryProgress,
                achievements = achievements,
                recentActivities = activities,
                insights = insights
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProgressUiState())
}
