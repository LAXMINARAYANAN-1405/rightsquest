package com.rightsquest.app.data.repository

import com.rightsquest.app.data.local.dao.*
import com.rightsquest.app.data.local.entity.ClaimedBookmarkXpEntity
import com.rightsquest.app.data.local.entity.CompletedScenariosEntity
import com.rightsquest.app.data.local.entity.RecentActivityEntity
import com.rightsquest.app.data.local.entity.SavedSummariesEntity
import com.rightsquest.app.data.local.entity.UserStatsEntity
import com.rightsquest.app.data.model.LegalRank
import com.rightsquest.app.data.model.OutcomeType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProgressRepository @Inject constructor(
    private val progressDao: ProgressDao,
    private val savedSummaryDao: SavedSummaryDao,
    private val userStatsDao: UserStatsDao,
    private val achievementDao: AchievementDao,
    private val recentActivityDao: RecentActivityDao,
    private val achievementManager: AchievementManager,
    private val learningAnalyticsDao: LearningAnalyticsDao,
    private val claimedBookmarkXpDao: ClaimedBookmarkXpDao,
    private val syncQueueManager: com.rightsquest.app.data.local.sync.SyncQueueManager
) {
    fun observeCompletedScenarioIds(userId: String): Flow<List<String>> =
        progressDao.getCompletedScenarioIds(userId)

    fun observeCompletedScenariosByCategory(userId: String, categoryId: String): Flow<List<CompletedScenariosEntity>> =
        progressDao.getCompletedScenariosByCategory(userId, categoryId)

    fun isScenarioCompleted(userId: String, scenarioId: String): Flow<Boolean> =
        progressDao.isScenarioCompleted(userId, scenarioId)

    fun observeUserStats(userId: String): Flow<UserStatsEntity?> =
        userStatsDao.observeUserStats(userId)

    fun observeRecentActivities(userId: String): Flow<List<RecentActivityEntity>> =
        recentActivityDao.observeRecentActivities(userId)

    fun observeAchievements(userId: String): Flow<List<com.rightsquest.app.data.local.entity.AchievementEntity>> =
        achievementDao.observeAchievements(userId)

    /**
     * Completes a scenario, updating completed scenarios, XP stats, streaks, activity feed, and badges.
     */
    suspend fun completeScenario(
        userId: String,
        scenarioId: String,
        categoryId: String,
        exploredChoicesCount: Int = 0,
        retryCount: Int = 0
    ) {
        // Seed badges for first-time profile setups
        achievementManager.seedAchievements(userId)

        val isAlreadyCompleted = progressDao.isScenarioCompleted(userId, scenarioId).firstOrNull() == true
        val now = System.currentTimeMillis()

        if (!isAlreadyCompleted) {
            // Insert completed scenario entry
            val completed = CompletedScenariosEntity(
                userId = userId,
                scenarioId = scenarioId,
                categoryId = categoryId,
                completedAt = now
            )
            progressDao.insert(completed)

            // Reward 100 XP for completing a scenario for the first time
            userStatsDao.addXp(userId, 100)

            // Record activity items for first-time completion
            val readableName = scenarioId.replace("-", " ").replaceFirstChar { it.uppercase() }
            recentActivityDao.insert(
                RecentActivityEntity(
                    userId = userId,
                    activityType = "scenario_completed",
                    titleEn = "Completed \"$readableName\" 🎓",
                    titleTa = "\"$readableName\" எனும் காட்சியை முடித்தீர்கள் 🎓",
                    timestamp = now
                )
            )
            recentActivityDao.insert(
                RecentActivityEntity(
                    userId = userId,
                    activityType = "xp_gained",
                    titleEn = "Earned +100 XP ⚡",
                    titleTa = "+100 XP பெற்றீர்கள் ⚡",
                    timestamp = now
                )
            )

            // Enqueue completed scenario operation for offline sync
            syncQueueManager.enqueue(
                userId = userId,
                operationType = com.rightsquest.app.data.local.model.SyncOperationType.CREATE,
                entityType = com.rightsquest.app.data.local.model.SyncEntityType.COMPLETED_SCENARIO,
                entityId = scenarioId,
                payloadMap = mapOf(
                    "scenarioId" to scenarioId,
                    "categoryId" to categoryId,
                    "completedAt" to now,
                    "exploredChoicesCount" to exploredChoicesCount,
                    "retryCount" to retryCount
                )
            )
        }

        // Update learning streaks
        val stats = achievementManager.updateStreak(userId, now)
        syncQueueManager.enqueueUserProfile(stats)

        // Evaluate achievements (runs for both first-time and replay sessions)
        val completedIds = progressDao.getCompletedScenarioIds(userId).firstOrNull() ?: emptyList()
        val distinctCount = completedIds.distinct().size

        // 1. First scenario badge
        achievementManager.incrementProgress(userId, "first_scenario", 1)

        // 2. Ten scenarios badge
        achievementManager.incrementProgress(userId, "ten_scenarios", 1)

        // 3. Careful thinker (explored >= 3 alternative choices)
        if (exploredChoicesCount >= 3) {
            achievementManager.incrementProgress(userId, "sharp_mind", 1)
        }

        // 4. Second chance (completed with retries)
        if (retryCount >= 1) {
            achievementManager.incrementProgress(userId, "second_chance", 1)
            achievementManager.incrementProgress(userId, "persistent_learner", 1)
        }

        // 5. Category-specific completions (5 scenarios per category)
        val categoryCompleted = progressDao.getCompletedScenariosByCategory(userId, categoryId).firstOrNull() ?: emptyList()
        val categoryDistinctCount = categoryCompleted.map { it.scenarioId }.distinct().size
        val targetBadgeId = when (categoryId) {
            "rent-law" -> "rent_defender"
            "wage-law" -> "wage_warrior"
            "consumer-protection-act" -> "consumer_expert"
            "posh-act" -> "posh_protector"
            else -> null
        }
        if (targetBadgeId != null && categoryDistinctCount >= 5) {
            achievementManager.incrementProgress(userId, targetBadgeId, 5)
        }

        // 6. Streak-based badges
        if (stats.currentStreak >= 7) {
            achievementManager.incrementProgress(userId, "seven_day_streak", 7)
        }
    }

    suspend fun clearProgress(userId: String) {
        progressDao.clearProgress(userId)
        userStatsDao.deleteStats(userId)
        achievementDao.deleteAchievements(userId)
        recentActivityDao.clearActivities(userId)
        learningAnalyticsDao.deleteEventsForUser(userId)
        claimedBookmarkXpDao.clearClaimedXp(userId)
    }

    fun observeSavedSummaries(userId: String): Flow<List<SavedSummariesEntity>> =
        savedSummaryDao.getSavedSummaries(userId)

    fun observeSavedSummary(userId: String, scenarioId: String): Flow<SavedSummariesEntity?> =
        savedSummaryDao.getSavedSummary(userId, scenarioId)

    /**
     * Bookmark successful recaps, rewarding +20 XP once per scenario and updating summaries achievements.
     */
    suspend fun saveSummary(userId: String, scenarioId: String, status: OutcomeType) {
        if (status != OutcomeType.SUCCESS) return

        // Seed badges for first-time profile setups
        achievementManager.seedAchievements(userId)

        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        val currentDate = sdf.format(Date())

        val newSummary = SavedSummariesEntity(
            scenarioId = scenarioId,
            userId = userId,
            date = currentDate,
            status = status
        )
        savedSummaryDao.insert(newSummary)

        val now = System.currentTimeMillis()
        recentActivityDao.insert(
            RecentActivityEntity(
                userId = userId,
                activityType = "summary_saved",
                titleEn = "Bookmarked a legal summary 📚",
                titleTa = "சட்டச் சுருக்கத்தைச் சேமித்தீர்கள் 📚",
                timestamp = now
            )
        )

        syncQueueManager.enqueue(
            userId = userId,
            operationType = com.rightsquest.app.data.local.model.SyncOperationType.CREATE,
            entityType = com.rightsquest.app.data.local.model.SyncEntityType.SAVED_SUMMARY,
            entityId = scenarioId,
            payloadMap = mapOf(
                "scenarioId" to scenarioId,
                "date" to currentDate,
                "status" to status.name
            )
        )

        // Award +20 XP strictly ONCE per scenarioId
        val isAlreadyClaimed = claimedBookmarkXpDao.isXpClaimed(userId, scenarioId)
        if (!isAlreadyClaimed) {
            claimedBookmarkXpDao.insert(ClaimedBookmarkXpEntity(userId = userId, scenarioId = scenarioId))
            userStatsDao.addXp(userId, 20)

            val updatedStats = userStatsDao.getUserStats(userId)
            if (updatedStats != null) {
                syncQueueManager.enqueueUserProfile(updatedStats)
            }

            syncQueueManager.enqueue(
                userId = userId,
                operationType = com.rightsquest.app.data.local.model.SyncOperationType.CREATE,
                entityType = com.rightsquest.app.data.local.model.SyncEntityType.CLAIMED_BOOKMARK_XP,
                entityId = scenarioId,
                payloadMap = mapOf(
                    "scenarioId" to scenarioId,
                    "claimedAt" to now
                )
            )

            recentActivityDao.insert(
                RecentActivityEntity(
                    userId = userId,
                    activityType = "xp_gained",
                    titleEn = "Earned +20 XP ⚡",
                    titleTa = "+20 XP பெற்றீர்கள் ⚡",
                    timestamp = now
                )
            )
        }

        // Increment summary keeper badge
        achievementManager.incrementProgress(userId, "summary_keeper", 1)
    }

    suspend fun deleteSavedSummary(userId: String, scenarioId: String) {
        savedSummaryDao.deleteSavedSummary(userId, scenarioId)
    }

    /**
     * Literacy Score = (completed scenarios / 20) * 100
     */
    fun observeLiteracyScore(userId: String): Flow<Int> =
        progressDao.getCompletedScenarioIds(userId).map { completedIds ->
            val distinctCount = completedIds.distinct().size
            val percentage = (distinctCount * 100) / 20
            minOf(percentage, 100)
        }

    /**
     * Dynamic legal ranking details derived from the current literacy score percentage
     */
    fun observeLegalRank(userId: String): Flow<LegalRank> =
        observeLiteracyScore(userId).map { score ->
            LegalRank.fromPercentage(score)
        }
}
