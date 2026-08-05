package com.rightsquest.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rightsquest.app.data.local.UserPreferencesStore
import com.rightsquest.app.data.local.entity.RecentActivityEntity
import com.rightsquest.app.data.local.entity.ScenarioEntity
import com.rightsquest.app.data.repository.AchievementManager
import com.rightsquest.app.data.repository.ProgressManager
import com.rightsquest.app.data.repository.ProgressRepository
import com.rightsquest.app.data.repository.AnalyticsRepository
import com.rightsquest.app.data.repository.AdaptiveLearningManager
import com.rightsquest.app.data.repository.Recommendation
import com.rightsquest.app.data.local.dao.LegalFactDao
import com.rightsquest.app.data.local.entity.LegalFactEntity
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import java.util.Calendar
import javax.inject.Inject

data class HomeUiState(
    val userName: String = "",
    val totalXP: Int = 0,
    val streak: Int = 0,
    val longestStreak: Int = 0,
    val literacyScore: Int = 0,
    val rankTitleEn: String = "Beginner",
    val rankTitleTa: String = "தொடக்கநிலை",
    val rankLevel: Int = 1,
    val categoryProgresses: Map<String, Int> = emptyMap(),
    val recommendedScenario: ScenarioEntity? = null,
    val recentActivities: List<RecentActivityEntity> = emptyList(),
    val recommendations: List<Recommendation> = emptyList(),
    val legalFactOfDay: LegalFactEntity? = null,
    val motivationQuoteEn: String = "",
    val motivationQuoteTa: String = "",
    val streakEncouragementEn: String = "",
    val streakEncouragementTa: String = ""
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    preferences: UserPreferencesStore,
    private val progressRepository: ProgressRepository,
    private val progressManager: ProgressManager,
    private val achievementManager: AchievementManager,
    private val analyticsRepository: AnalyticsRepository,
    private val adaptiveLearningManager: AdaptiveLearningManager,
    private val legalFactDao: LegalFactDao,
    private val firebaseAuth: FirebaseAuth
) : ViewModel() {

    private fun getUserId(): String {
        return firebaseAuth.currentUser?.uid ?: "local_user"
    }

    val uiState: StateFlow<HomeUiState> = flow {
        val userId = getUserId()
        emit(userId)
    }.flatMapLatest { userId ->
        val userNameFlow = preferences.userName.map { it.ifBlank { "Learner" } }
        val userStatsFlow = progressRepository.observeUserStats(userId)
        val literacyScoreFlow = progressRepository.observeLiteracyScore(userId)
        val categoryProgressesFlow = progressManager.observeCategoryCompletionPercentages(userId)
        val recommendedScenarioFlow = progressManager.observeRecommendedNextScenario(userId)
        val recentActivitiesFlow = progressRepository.observeRecentActivities(userId)
        val analyticsEventsFlow = analyticsRepository.observeAllEvents(userId)
        val recommendationsFlow = adaptiveLearningManager.observeAdaptiveRecommendations(userId, analyticsEventsFlow)
        val legalFactFlow = legalFactDao.getAll().map { allFacts ->
            if (allFacts.isEmpty()) null else {
                val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
                allFacts[dayOfYear % allFacts.size]
            }
        }

        // Group stats and literacy into a single flow to keep the outer combine under 5 elements
        val statsAndLiteracyFlow = combine(userStatsFlow, literacyScoreFlow) { stats, literacy ->
            stats to literacy
        }
        val recsAndFactFlow = combine(recommendationsFlow, legalFactFlow) { recs, fact ->
            recs to fact
        }
        val categoryAndRecommendedFlow = combine(categoryProgressesFlow, recommendedScenarioFlow) { catProg, recScen ->
            catProg to recScen
        }

        combine(
            userNameFlow,
            statsAndLiteracyFlow,
            recsAndFactFlow,
            categoryAndRecommendedFlow,
            recentActivitiesFlow
        ) { name, statsAndLit, recsAndFact, categoryAndRec, activities ->
            val (stats, literacy) = statsAndLit
            val (recs, fact) = recsAndFact
            val (categoryProgress, recommended) = categoryAndRec

            val streak = stats?.currentStreak ?: 0
            val xp = stats?.xp ?: 0
            val rank = achievementManager.getRankForXp(xp)
            
            // Streak encouragement message
            val streakEn = if (streak == 0) "Start your streak today! Complete 1 scenario to light the fire. 🔥" else "Keep the flame burning! You're on a $streak-day streak. 🔥"
            val streakTa = if (streak == 0) "இன்றே உங்கள் தொடரைத் தொடங்குங்கள்! நெருப்பை மூட்ட 1 காட்சியை முடியுங்கள். 🔥" else "நெருப்பை அணையாமல் வைத்திருங்கள்! நீங்கள் $streak-நாள் தொடரில் உள்ளீர்கள். 🔥"

            // Motivation Quotes
            val quotes = listOf(
                "Knowledge of the law is the beginning of safety." to "சட்டத்தைப் பற்றிய அறிவே பாதுகாப்பின் தொடக்கம்.",
                "Understanding your rights is your strongest shield." to "உங்கள் உரிமைகளைப் புரிந்துகொள்வதே உங்களின் வலிமையான கேடயம்.",
                "Equality under the law is the bedrock of justice." to "சட்டத்தின் முன் சமத்துவமே நீதியின் அடித்தளம்.",
                "Empower yourself today with legal wisdom." to "சட்ட ஞானத்தால் இன்று உங்களை மேம்படுத்துங்கள்.",
                "Every step in learning is a step towards empowerment." to "கற்றலில் ஒவ்வொரு அடியும் அதிகாரமளித்தலை நோக்கிய ஒரு அடியாகும்."
            )
            val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
            val (quoteEn, quoteTa) = quotes[dayOfYear % quotes.size]

            HomeUiState(
                userName = name,
                totalXP = xp,
                streak = streak,
                longestStreak = stats?.longestStreak ?: 0,
                literacyScore = literacy,
                rankTitleEn = rank.titleEn,
                rankTitleTa = rank.titleTa,
                rankLevel = rank.level,
                categoryProgresses = categoryProgress,
                recommendedScenario = recommended,
                recentActivities = activities,
                recommendations = recs,
                legalFactOfDay = fact,
                motivationQuoteEn = quoteEn,
                motivationQuoteTa = quoteTa,
                streakEncouragementEn = streakEn,
                streakEncouragementTa = streakTa
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())
}
