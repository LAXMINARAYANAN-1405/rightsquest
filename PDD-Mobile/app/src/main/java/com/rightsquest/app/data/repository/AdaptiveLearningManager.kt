package com.rightsquest.app.data.repository

import com.rightsquest.app.data.local.entity.LawCategoryEntity
import com.rightsquest.app.data.local.entity.ScenarioEntity
import com.rightsquest.app.data.local.entity.LearningAnalyticsEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.Calendar
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

enum class RecommendationType {
    RECOVERY,       // Recovery path after a failure
    FOCUS_AREA,     // Focus on a weak category (supportive framing)
    SUGGESTED_REVIEW,// Review a scenario that required multiple retries
    STREAK_BOOST,   // Streak continuity motivation
    PROGRESSION     // Standard mastery-based progression
}

data class Recommendation(
    val type: RecommendationType,
    val titleEn: String,
    val titleTa: String,
    val descriptionEn: String,
    val descriptionTa: String,
    val scenarioId: String? = null,
    val categoryId: String? = null
)

enum class ConfidenceLevel {
    CONFIDENT_MASTERY,
    DEVELOPING_MASTERY,
    REVIEW_RECOMMENDED,
    NOT_STARTED
}

data class AnalyticsInsights(
    val peakDomain: LawCategoryEntity?,
    val focusArea: LawCategoryEntity?,
    val scenarioConfidence: Map<String, ConfidenceLevel>,
    val persistenceHeatmap: Map<String, Int>, // Day of week (e.g. "Mon", "Tue") -> Activity level
    val learningJourneyAccuracy: List<Double>, // List of recent accuracy rates (0.0 to 1.0)
    val masteryPercentage: Int, // % of completed scenarios done with 0 retries
    val averageCompletionTimeMs: Long,
    val totalTimeSpentMs: Long,
    val decisionsCount: Int,
    val accuracyLabelEn: String,
    val accuracyLabelTa: String
)

@Singleton
class AdaptiveLearningManager @Inject constructor(
    private val progressRepository: ProgressRepository,
    private val scenarioRepository: ScenarioRepository,
    private val learnRepository: LearnRepository
) {
    /**
     * Observes and generates personalized recommendations.
     */
    fun observeAdaptiveRecommendations(
        userId: String,
        analyticsEventsFlow: Flow<List<LearningAnalyticsEntity>>
    ): Flow<List<Recommendation>> {
        return combine(
            learnRepository.observeCategoriesWithScenarios(),
            progressRepository.observeCompletedScenarioIds(userId),
            progressRepository.observeUserStats(userId),
            analyticsEventsFlow
        ) { categoriesWithScenarios, completedIds, stats, events ->
            val recommendations = mutableListOf<Recommendation>()
            val completedSet = completedIds.toSet()
            val allScenarios = categoriesWithScenarios.flatMap { it.scenarios }
            val scenarioMap = allScenarios.associateBy { it.id }

            // 1. RECOVERY PATH: Find recent failures (LOSS_OUTCOME) not yet completed
            val recentLosses = events
                .filter { it.eventType == "LOSS_OUTCOME" && it.scenarioId !in completedSet }
                .distinctBy { it.scenarioId }
                .take(2)

            for (loss in recentLosses) {
                val sc = scenarioMap[loss.scenarioId]
                if (sc != null) {
                    recommendations.add(
                        Recommendation(
                            type = RecommendationType.RECOVERY,
                            titleEn = "Let's conquer \"${sc.titleEn}\"! ⚡",
                            titleTa = "\"${sc.titleTa}\" - இம்முறை வெல்வோம்! ⚡",
                            descriptionEn = "You encountered a challenge here recently. Let's try another path to succeed!",
                            descriptionTa = "இங்கு உங்களுக்கு சவால் ஏற்பட்டது. வெற்றியைப் பெற மாற்று வழியை முயலுங்கள்!",
                            scenarioId = sc.id,
                            categoryId = sc.categoryId
                        )
                    )
                }
            }

            // 2. FOCUS AREA: Identify category with highest failure rate or retries
            val categoryStats = categoriesWithScenarios.map { catWithSc ->
                val catId = catWithSc.category.id
                val catScenarios = catWithSc.scenarios.map { it.id }.toSet()
                
                // Count failures (LOSS_OUTCOME) or wrong choices in this category
                val catFailures = events.count { it.categoryId == catId && (it.eventType == "LOSS_OUTCOME" || it.eventType == "WRONG_CHOICE") }
                val completedCount = catWithSc.scenarios.count { it.id in completedSet }
                val completionPct = if (catWithSc.scenarios.isEmpty()) 100 else (completedCount * 100) / catWithSc.scenarios.size
                
                Triple(catWithSc.category, completionPct, catFailures)
            }

            // A Focus Area is a category that is incomplete (< 100%) and has the most failures
            val focusCat = categoryStats
                .filter { it.second < 100 }
                .maxByOrNull { it.third } // Max failures
                ?.first

            if (focusCat != null && recommendations.isEmpty()) {
                val nextUncompleted = categoriesWithScenarios
                    .firstOrNull { it.category.id == focusCat.id }
                    ?.scenarios
                    ?.firstOrNull { it.id !in completedSet }

                if (nextUncompleted != null) {
                    recommendations.add(
                        Recommendation(
                            type = RecommendationType.FOCUS_AREA,
                            titleEn = "Focus Area: ${focusCat.titleEn} 🎯",
                            titleTa = "கவனம் செலுத்த வேண்டிய பகுதி: ${focusCat.titleTa} 🎯",
                            descriptionEn = "Practice makes progress! Let's explore \"${nextUncompleted.titleEn}\" to build your strength here.",
                            descriptionTa = "பயிற்சியே முன்னேற்றம் தரும்! உங்கள் திறனை மேம்படுத்த \"${nextUncompleted.titleTa}\" என்ற காட்சியைப் பாருங்கள்.",
                            scenarioId = nextUncompleted.id,
                            categoryId = focusCat.id
                        )
                    )
                }
            }

            // 3. SUGGESTED REVIEW: Completed scenarios that took 2+ retries
            val reviewCandidates = events
                .filter { it.eventType == "SCENARIO_COMPLETED" && it.retryCount >= 2 }
                .mapNotNull { scenarioMap[it.scenarioId] }
                .distinctBy { it.id }
                .take(1)

            for (sc in reviewCandidates) {
                recommendations.add(
                    Recommendation(
                        type = RecommendationType.SUGGESTED_REVIEW,
                        titleEn = "Review & Solidify: ${sc.titleEn} 📖",
                        titleTa = "மீள்பார்வை செய்து உறுதிப்படுத்துங்கள்: ${sc.titleTa} 📖",
                        descriptionEn = "You improved after retries. Review it once more to confidently lock in this legal concept!",
                        descriptionTa = "முயற்சிகளுக்குப் பின் மேம்பட்டுள்ளீர்கள். இந்த சட்டக் கருத்தை மனதில் பதிக்க மீண்டும் ஒருமுறை பாருங்கள்!",
                        scenarioId = sc.id,
                        categoryId = sc.categoryId
                    )
                )
            }

            // 4. STREAK BOOST: Motivation if streak is active
            val streak = stats?.currentStreak ?: 0
            if (streak >= 1) {
                recommendations.add(
                    Recommendation(
                        type = RecommendationType.STREAK_BOOST,
                        titleEn = "Keep the Flame Burning! 🔥",
                        titleTa = "தொடர்ச்சியைத் தக்கவையுங்கள்! 🔥",
                        descriptionEn = "You are on a $streak-day streak. Complete one scenario today to keep your learning momentum alive!",
                        descriptionTa = "நீங்கள் $streak நாட்கள் தொடரில் உள்ளீர்கள். உங்கள் கற்றல் வேகத்தைத் தக்கவைக்க இன்று ஒரு காட்சியை முடியுங்கள்!"
                    )
                )
            }

            // 5. PROGRESSION PATH: Recommend the next uncompleted scenario overall
            if (recommendations.none { it.type == RecommendationType.PROGRESSION }) {
                val nextOverall = allScenarios.firstOrNull { it.id !in completedSet }
                if (nextOverall != null) {
                    recommendations.add(
                        Recommendation(
                            type = RecommendationType.PROGRESSION,
                            titleEn = "Your Next Legal Quest 🎓",
                            titleTa = "உங்கள் அடுத்த சட்டப் பயணம் 🎓",
                            descriptionEn = "Ready for the next step? Dive into \"${nextOverall.titleEn}\" now.",
                            descriptionTa = "அடுத்த படிக்குத் தயாரா? \"${nextOverall.titleTa}\" என்ற காட்சிக்குள் நுழையுங்கள்.",
                            scenarioId = nextOverall.id,
                            categoryId = nextOverall.categoryId
                        )
                    )
                }
            }

            recommendations
        }
    }

    /**
     * Computes advanced analytics insights from progress and logged events.
     */
    fun observeAnalyticsInsights(
        userId: String,
        analyticsEventsFlow: Flow<List<LearningAnalyticsEntity>>
    ): Flow<AnalyticsInsights> {
        return combine(
            learnRepository.observeCategoriesWithScenarios(),
            progressRepository.observeCompletedScenarioIds(userId),
            analyticsEventsFlow
        ) { categoriesWithScenarios, completedIds, events ->
            val completedSet = completedIds.toSet()
            val allScenarios = categoriesWithScenarios.flatMap { it.scenarios }
            val scenarioMap = allScenarios.associateBy { it.id }

            // 1. Peak Domain & Focus Area (Strongest/Weakest)
            var peakCat: LawCategoryEntity? = null
            var focusCat: LawCategoryEntity? = null
            var maxCompletion = -1
            var minCompletion = 101
            var bestFailCount = 9999
            var worstFailCount = -1

            for (catWithSc in categoriesWithScenarios) {
                val cat = catWithSc.category
                val catScIds = catWithSc.scenarios.map { it.id }
                if (catScIds.isEmpty()) continue

                val completedCount = catScIds.count { it in completedSet }
                val completionPct = (completedCount * 100) / catScIds.size
                
                val catEvents = events.filter { it.categoryId == cat.id }
                val catFailures = catEvents.count { it.eventType == "LOSS_OUTCOME" || it.eventType == "WRONG_CHOICE" }

                // Peak Domain: highest completion %, lowest failures
                if (completionPct > maxCompletion || (completionPct == maxCompletion && catFailures < bestFailCount)) {
                    maxCompletion = completionPct
                    bestFailCount = catFailures
                    peakCat = cat
                }

                // Focus Area: lowest completion %, highest failures
                if (completionPct < minCompletion || (completionPct == minCompletion && catFailures > worstFailCount)) {
                    minCompletion = completionPct
                    worstFailCount = catFailures
                    focusCat = cat
                }
            }

            // If everything is untouched, default to null or first category
            if (completedSet.isEmpty()) {
                peakCat = null
                focusCat = categoriesWithScenarios.firstOrNull()?.category
            }

            // 2. Confidence Estimation per Scenario
            val confidenceMap = mutableMapOf<String, ConfidenceLevel>()
            val completedEvents = events.filter { it.eventType == "SCENARIO_COMPLETED" }.associateBy { it.scenarioId }
            
            for (sc in allScenarios) {
                val isCompleted = sc.id in completedSet
                val scEvents = events.filter { it.scenarioId == sc.id }
                val losses = scEvents.count { it.eventType == "LOSS_OUTCOME" }
                val completedEvent = completedEvents[sc.id]

                val level = when {
                    isCompleted -> {
                        // confident if completed with 0 retries and fast completion time (< 45s)
                        val retries = completedEvent?.retryCount ?: 0
                        val time = completedEvent?.completionTimeMs ?: 0L
                        if (retries == 0 && time > 0 && time < 45_000L) {
                            ConfidenceLevel.CONFIDENT_MASTERY
                        } else {
                            ConfidenceLevel.DEVELOPING_MASTERY
                        }
                    }
                    losses >= 2 -> ConfidenceLevel.REVIEW_RECOMMENDED
                    scEvents.isNotEmpty() -> ConfidenceLevel.REVIEW_RECOMMENDED
                    else -> ConfidenceLevel.NOT_STARTED
                }
                confidenceMap[sc.id] = level
            }

            // 3. Persistence Heatmap (Monday to Sunday activity counts)
            val heatmap = mutableMapOf(
                "Mon" to 0, "Tue" to 0, "Wed" to 0, "Thu" to 0, "Fri" to 0, "Sat" to 0, "Sun" to 0
            )
            val days = arrayOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
            val cal = Calendar.getInstance()

            for (event in events) {
                cal.timeInMillis = event.timestamp
                val dayOfWeekIndex = cal.get(Calendar.DAY_OF_WEEK) - 1 // Calendar.SUNDAY is 1
                val dayName = days[dayOfWeekIndex.coerceIn(0, 6)]
                heatmap[dayName] = (heatmap[dayName] ?: 0) + 1
            }

            // 4. Learning Journey Accuracy Trend
            // Calculate accuracy rate of choices: correct completions / (correct completions + wrong choices)
            // Let's compute accuracy trend of completed scenarios in chronological order
            val completionsChronological = events
                .filter { it.eventType == "SCENARIO_COMPLETED" }
                .sortedBy { it.timestamp }

            val journeyTrend = completionsChronological.map {
                // accuracy = 1.0 / (1.0 + retryCount)
                1.0 / (1.0 + it.retryCount.coerceAtLeast(0))
            }

            // 5. Mastery Percentage
            val completedRuns = completionsChronological.size
            val perfectRuns = completionsChronological.count { it.retryCount == 0 }
            val masteryPct = if (completedRuns == 0) 0 else (perfectRuns * 100) / completedRuns

            // 6. Time and Decision stats
            val completedWithTime = completionsChronological.filter { it.completionTimeMs > 0 }
            val avgTime = if (completedWithTime.isEmpty()) 0L else completedWithTime.map { it.completionTimeMs }.sum() / completedWithTime.size
            val totalTime = events.filter { it.eventType == "SCENARIO_COMPLETED" }.sumOf { it.completionTimeMs }

            val totalWrongChoices = events.count { it.eventType == "WRONG_CHOICE" }
            val totalCompletions = completionsChronological.size
            val totalDecisions = totalWrongChoices + totalCompletions
            val rawAccuracy = if (totalDecisions == 0) 0.0 else (totalCompletions.toDouble() / totalDecisions.toDouble())

            val (labelEn, labelTa) = when {
                totalDecisions == 0 -> "Let's get started!" to "தொடங்குங்கள்!"
                rawAccuracy >= 0.85 -> "Confident Decision Maker 🌟" to "நம்பிக்கையான முடிவெடுப்பவர் 🌟"
                rawAccuracy >= 0.60 -> "Growing Knowledge Maker 📈" to "வளரும் அறிவாற்றல் உடையவர் 📈"
                else -> "Active Learner 📚" to "ஆர்வமுள்ள கற்றறிவாளர் 📚"
            }

            AnalyticsInsights(
                peakDomain = peakCat,
                focusArea = focusCat,
                scenarioConfidence = confidenceMap,
                persistenceHeatmap = heatmap,
                learningJourneyAccuracy = journeyTrend,
                masteryPercentage = masteryPct,
                averageCompletionTimeMs = avgTime,
                totalTimeSpentMs = totalTime,
                decisionsCount = totalDecisions,
                accuracyLabelEn = labelEn,
                accuracyLabelTa = labelTa
            )
        }
    }
}
