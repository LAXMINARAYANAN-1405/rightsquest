package com.rightsquest.app.data.repository

import com.rightsquest.app.data.local.dao.AchievementDao
import com.rightsquest.app.data.local.dao.RecentActivityDao
import com.rightsquest.app.data.local.dao.UserStatsDao
import com.rightsquest.app.data.local.entity.AchievementEntity
import com.rightsquest.app.data.local.entity.RecentActivityEntity
import com.rightsquest.app.data.local.entity.UserStatsEntity
import com.rightsquest.app.data.model.LegalRank
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AchievementManager @Inject constructor(
    private val userStatsDao: UserStatsDao,
    private val achievementDao: AchievementDao,
    private val recentActivityDao: RecentActivityDao,
    private val syncQueueManager: com.rightsquest.app.data.local.sync.SyncQueueManager
) {

    /**
     * Map total XP to premium ranks/titles
     */
    fun getRankForXp(xp: Int): LegalRank {
        return when {
            xp < 500 -> LegalRank(
                percentage = (xp * 100) / 500,
                titleEn = "Beginner",
                titleTa = "தொடக்கநிலை",
                level = 1,
                labelEn = "Explore your first laws!",
                labelTa = "உங்கள் முதல் சட்டங்களை ஆராயுங்கள்!"
            )
            xp < 1000 -> LegalRank(
                percentage = ((xp - 500) * 100) / 500,
                titleEn = "Aware Citizen",
                titleTa = "விழிப்புணர்வுள்ள குடிமகன்",
                level = 2,
                labelEn = "Awareness is power!",
                labelTa = "விழிப்புணர்வே சக்தி!"
            )
            xp < 2000 -> LegalRank(
                percentage = ((xp - 1000) * 100) / 1000,
                titleEn = "Rights Explorer",
                titleTa = "உரிமை ஆய்வாளர்",
                level = 3,
                labelEn = "Diving deeper into rights!",
                labelTa = "உரிமைகளில் ஆழமாக முழுகுதல்!"
            )
            xp < 3500 -> LegalRank(
                percentage = ((xp - 2000) * 100) / 1500,
                titleEn = "Legal Advocate",
                titleTa = "சட்ட ஆதரவாளர்",
                level = 4,
                labelEn = "Advocating for justice!",
                labelTa = "நீதிக்காக வாதிடுதல்!"
            )
            xp < 5000 -> LegalRank(
                percentage = ((xp - 3500) * 100) / 1500,
                titleEn = "Rights Defender",
                titleTa = "உரிமை பாதுகாவலர்",
                level = 5,
                labelEn = "Standing up for the vulnerable!",
                labelTa = "பாதிக்கப்படக்கூடியவர்களுக்காக நிற்பது!"
            )
            else -> LegalRank(
                percentage = 100,
                titleEn = "Justice Guardian",
                titleTa = "நீதி காவலர்",
                level = 6,
                labelEn = "A pillar of legal literacy!",
                labelTa = "சட்ட விழிப்புணர்வின் தூண்!"
            )
        }
    }

    /**
     * Seeds the 11 default achievements if they don't already exist for this user.
     */
    suspend fun seedAchievements(userId: String) {
        val achievements = listOf(
            AchievementEntity(
                userId = userId,
                achievementId = "first_scenario",
                titleEn = "First Steps",
                titleTa = "முதல் படிகள்",
                descriptionEn = "Complete your first legal scenario.",
                descriptionTa = "உங்கள் முதல் சட்டக் காட்சியினை நிறைவு செய்யுங்கள்.",
                maxProgress = 1,
                badgeIcon = "🚶"
            ),
            AchievementEntity(
                userId = userId,
                achievementId = "sharp_mind",
                titleEn = "Careful Thinker",
                titleTa = "கவனமான சிந்தனையாளர்",
                descriptionEn = "Explore at least 3 choices in a single scenario session.",
                descriptionTa = "ஒரு காட்சியில் 3 மாற்றுத் தேர்வுகளை ஆராயுங்கள்.",
                maxProgress = 1,
                badgeIcon = "🧠"
            ),
            AchievementEntity(
                userId = userId,
                achievementId = "second_chance",
                titleEn = "Second Chance",
                titleTa = "இரண்டாவது வாய்ப்பு",
                descriptionEn = "Successfully complete a scenario after at least 1 retry.",
                descriptionTa = "குறைந்தபட்சம் ஒரு முறை மீண்டும் முயற்சித்த பிறகு வெற்றிகரமாக முடிக்கவும்.",
                maxProgress = 1,
                badgeIcon = "🔄"
            ),
            AchievementEntity(
                userId = userId,
                achievementId = "persistent_learner",
                titleEn = "Growth Mindset",
                titleTa = "வளர்ச்சி மனப்பான்மை",
                descriptionEn = "Complete 3 scenarios where you learned from warnings and retried.",
                descriptionTa = "எச்சரிக்கைகளிலிருந்து கற்றுக்கொண்டு மீண்டும் முயற்சித்த 3 காட்சிகளை முடிக்கவும்.",
                maxProgress = 3,
                badgeIcon = "🌱"
            ),
            AchievementEntity(
                userId = userId,
                achievementId = "rent_defender",
                titleEn = "Rent Defender",
                titleTa = "வாடகை பாதுகாவலர்",
                descriptionEn = "Complete all Rent & Tenancy scenarios.",
                descriptionTa = "அனைத்து வாடகை மற்றும் குத்தகை காட்சிகளையும் நிறைவு செய்யுங்கள்.",
                maxProgress = 5,
                badgeIcon = "🏠"
            ),
            AchievementEntity(
                userId = userId,
                achievementId = "wage_warrior",
                titleEn = "Wage Warrior",
                titleTa = "ஊதியப் போராளி",
                descriptionEn = "Complete all Wage & Salary scenarios.",
                descriptionTa = "அனைத்து ஊதியம் மற்றும் சம்பள காட்சிகளையும் நிறைவு செய்யுங்கள்.",
                maxProgress = 5,
                badgeIcon = "💼"
            ),
            AchievementEntity(
                userId = userId,
                achievementId = "consumer_expert",
                titleEn = "Consumer Expert",
                titleTa = "நுகர்வோர் நிபுணர்",
                descriptionEn = "Complete all Consumer Protection scenarios.",
                descriptionTa = "அனைத்து நுகர்வோர் பாதுகாப்பு காட்சிகளையும் நிறைவு செய்யுங்கள்.",
                maxProgress = 5,
                badgeIcon = "🛍️"
            ),
            AchievementEntity(
                userId = userId,
                achievementId = "posh_protector",
                titleEn = "POSH Protector",
                titleTa = "POSH பாதுகாவலர்",
                descriptionEn = "Complete all POSH Act scenarios.",
                descriptionTa = "அனைத்து POSH சட்டக் காட்சிகளையும் நிறைவு செய்யுங்கள்.",
                maxProgress = 5,
                badgeIcon = "🛡️"
            ),
            AchievementEntity(
                userId = userId,
                achievementId = "summary_keeper",
                titleEn = "Summary Keeper",
                titleTa = "சுருக்கக் காப்பாளர்",
                descriptionEn = "Save 5 legal summaries to your bookmarks.",
                descriptionTa = "உங்கள் புக்மார்க்குகளில் 5 சட்டச் சுருக்கங்களைச் சேமிக்கவும்.",
                maxProgress = 5,
                badgeIcon = "📚"
            ),
            AchievementEntity(
                userId = userId,
                achievementId = "seven_day_streak",
                titleEn = "Consistent Scholar",
                titleTa = "சீரான அறிஞர்",
                descriptionEn = "Maintain a 7-day learning streak.",
                descriptionTa = "7 நாள் கற்றல் தொடர்ச்சியைப் பராமரிக்கவும்.",
                maxProgress = 7,
                badgeIcon = "🔥"
            ),
            AchievementEntity(
                userId = userId,
                achievementId = "ten_scenarios",
                titleEn = "Legal Scholar",
                titleTa = "சட்ட அறிஞர்",
                descriptionEn = "Complete 10 total legal scenarios.",
                descriptionTa = "மொத்தம் 10 சட்டக் காட்சிகளை நிறைவு செய்யுங்கள்.",
                maxProgress = 10,
                badgeIcon = "🎓"
            )
        )
        achievementDao.insertAll(achievements)
    }

    /**
     * Compute and update streaks, with Streak Forgiveness / Grace Day mechanism.
     */
    suspend fun updateStreak(userId: String, now: Long): UserStatsEntity {
        val stats = userStatsDao.ensureUserStatsExists(userId)

        val lastActive = stats.lastActiveTimestamp
        if (lastActive == 0L) {
            // First time active
            val updated = stats.copy(
                currentStreak = maxOf(stats.currentStreak, 1),
                longestStreak = maxOf(stats.longestStreak, 1),
                lastActiveTimestamp = now
            )
            userStatsDao.insert(updated)
            recentActivityDao.insert(
                RecentActivityEntity(
                    userId = userId,
                    activityType = "streak_milestone",
                    titleEn = "Started a learning streak! 🔥",
                    titleTa = "கற்றல் தொடர்ச்சியைத் தொடங்கினீர்கள்! 🔥",
                    timestamp = now
                )
            )
            return updated
        }

        if (isSameDay(lastActive, now)) {
            // Already active today, just update timestamp and ensure streak is at least 1
            val newStreak = if (stats.currentStreak == 0) 1 else stats.currentStreak
            val updated = stats.copy(
                currentStreak = newStreak,
                longestStreak = maxOf(stats.longestStreak, newStreak),
                lastActiveTimestamp = now
            )
            userStatsDao.insert(updated)
            return updated
        } else if (isConsecutiveDay(lastActive, now)) {
            // Consecutive day! Increment streak
            val newStreak = stats.currentStreak + 1
            val updated = stats.copy(
                currentStreak = newStreak,
                longestStreak = maxOf(stats.longestStreak, newStreak),
                lastActiveTimestamp = now
            )
            userStatsDao.insert(updated)
            recentActivityDao.insert(
                RecentActivityEntity(
                    userId = userId,
                    activityType = "streak_milestone",
                    titleEn = "Maintained streak: $newStreak Days! 🔥",
                    titleTa = "தொடர்ச்சியைப் பராமரித்தீர்கள்: $newStreak நாட்கள்! 🔥",
                    timestamp = now
                )
            )
            return updated
        } else if (isGraceDay(lastActive, now)) {
            // Lapsed exactly 1 day (active 2 days ago). Apply streak forgiveness!
            val newStreak = stats.currentStreak + 1
            val updated = stats.copy(
                currentStreak = newStreak,
                longestStreak = maxOf(stats.longestStreak, newStreak),
                lastActiveTimestamp = now,
                graceDaysUsed = stats.graceDaysUsed + 1
            )
            userStatsDao.insert(updated)
            // Add a grace activity feed item
            recentActivityDao.insert(
                RecentActivityEntity(
                    userId = userId,
                    activityType = "streak_grace",
                    titleEn = "Streak Forgiven! Welcome back! ✨",
                    titleTa = "தொடர்ச்சி மன்னிக்கப்பட்டது! மீண்டும் வருக! ✨",
                    timestamp = now
                )
            )
            return updated
        } else {
            // Reset streak to 1
            val updated = stats.copy(
                currentStreak = 1,
                longestStreak = maxOf(stats.longestStreak, 1),
                lastActiveTimestamp = now
            )
            userStatsDao.insert(updated)
            recentActivityDao.insert(
                RecentActivityEntity(
                    userId = userId,
                    activityType = "streak_milestone",
                    titleEn = "Started a new streak! 🔥",
                    titleTa = "புதிய தொடர்ச்சியைத் தொடங்கினீர்கள்! 🔥",
                    timestamp = now
                )
            )
            return updated
        }
    }

    /**
     * Increment an achievement's progress, checking unlocks and adding recent activity triggers.
     */
    suspend fun incrementProgress(userId: String, achievementId: String, increment: Int = 1) {
        val achievement = achievementDao.getAchievementSync(userId, achievementId) ?: return
        if (achievement.isUnlocked) return

        val newProgress = minOf(achievement.maxProgress, achievement.progress + increment)
        val shouldUnlock = newProgress >= achievement.maxProgress

        achievementDao.updateProgress(userId, achievementId, newProgress, shouldUnlock)

        if (shouldUnlock) {
            val now = System.currentTimeMillis()
            recentActivityDao.insert(
                RecentActivityEntity(
                    userId = userId,
                    activityType = "achievement_unlocked",
                    titleEn = "Unlocked Badge: ${achievement.titleEn} ${achievement.badgeIcon}",
                    titleTa = "பேட்ஜைத் திறந்தீர்கள்: ${achievement.titleTa} ${achievement.badgeIcon}",
                    timestamp = now
                )
            )

            syncQueueManager.enqueue(
                userId = userId,
                operationType = com.rightsquest.app.data.local.model.SyncOperationType.CREATE,
                entityType = com.rightsquest.app.data.local.model.SyncEntityType.ACHIEVEMENT,
                entityId = achievementId,
                payloadMap = mapOf(
                    "achievementId" to achievementId,
                    "unlockedAt" to now,
                    "isUnlocked" to true
                )
            )
        }
    }

    /**
     * Check if two epoch times are on the same calendar day
     */
    private fun isSameDay(time1: Long, time2: Long): Boolean {
        val fmt = SimpleDateFormat("yyyyMMdd", Locale.US)
        return fmt.format(Date(time1)) == fmt.format(Date(time2))
    }

    /**
     * Check if two dates are consecutive calendar days
     */
    private fun isConsecutiveDay(timeYesterday: Long, timeToday: Long): Boolean {
        val fmt = SimpleDateFormat("yyyyMMdd", Locale.US)
        val cal = Calendar.getInstance().apply {
            time = Date(timeYesterday)
            add(Calendar.DAY_OF_YEAR, 1)
        }
        val nextDay = fmt.format(cal.time)
        val today = fmt.format(Date(timeToday))
        return nextDay == today
    }

    /**
     * Checks if it is a Grace Day (active exactly 2 calendar days ago)
     */
    private fun isGraceDay(timeBeforeYesterday: Long, timeToday: Long): Boolean {
        val fmt = SimpleDateFormat("yyyyMMdd", Locale.US)
        val cal = Calendar.getInstance().apply {
            time = Date(timeBeforeYesterday)
            add(Calendar.DAY_OF_YEAR, 2)
        }
        val targetDay = fmt.format(cal.time)
        val today = fmt.format(Date(timeToday))
        return targetDay == today
    }
}
