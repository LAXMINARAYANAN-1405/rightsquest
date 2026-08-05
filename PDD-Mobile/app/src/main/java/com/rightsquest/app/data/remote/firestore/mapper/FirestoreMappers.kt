package com.rightsquest.app.data.remote.firestore.mapper

import com.rightsquest.app.data.local.entity.AchievementEntity
import com.rightsquest.app.data.local.entity.ClaimedBookmarkXpEntity
import com.rightsquest.app.data.local.entity.CompletedScenariosEntity
import com.rightsquest.app.data.local.entity.SavedSummariesEntity
import com.rightsquest.app.data.local.entity.UserStatsEntity
import com.rightsquest.app.data.model.OutcomeType
import com.rightsquest.app.data.remote.firestore.dto.AchievementFirestoreDto
import com.rightsquest.app.data.remote.firestore.dto.ClaimedBookmarkXpFirestoreDto
import com.rightsquest.app.data.remote.firestore.dto.CompletedScenarioFirestoreDto
import com.rightsquest.app.data.remote.firestore.dto.SavedSummaryFirestoreDto
import com.rightsquest.app.data.remote.firestore.dto.UserFirestoreDto
import com.rightsquest.app.data.remote.firestore.dto.UserSettingsDto

object FirestoreMappers {

    fun UserStatsEntity.toFirestoreDto(
        name: String = "",
        email: String = "",
        preferredLanguage: String = "en",
        joinedDate: Long = System.currentTimeMillis(),
        settings: UserSettingsDto? = null
    ): UserFirestoreDto {
        return UserFirestoreDto(
            userId = userId,
            name = name,
            email = email,
            preferredLanguage = preferredLanguage,
            joinedDate = joinedDate,
            lastActiveDate = lastActiveTimestamp,
            totalXP = xp,
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            graceDaysUsed = graceDaysUsed,
            settings = settings
        )
    }

    fun UserFirestoreDto.toUserStatsEntity(): UserStatsEntity {
        return UserStatsEntity(
            userId = userId,
            xp = totalXP,
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            lastActiveTimestamp = lastActiveDate,
            graceDaysUsed = graceDaysUsed
        )
    }

    fun CompletedScenariosEntity.toFirestoreDto(
        exploredChoicesCount: Int = 0,
        retryCount: Int = 0
    ): CompletedScenarioFirestoreDto {
        return CompletedScenarioFirestoreDto(
            scenarioId = scenarioId,
            categoryId = categoryId,
            completedAt = completedAt,
            exploredChoicesCount = exploredChoicesCount,
            retryCount = retryCount
        )
    }

    fun CompletedScenarioFirestoreDto.toEntity(userId: String): CompletedScenariosEntity {
        return CompletedScenariosEntity(
            userId = userId,
            scenarioId = scenarioId,
            categoryId = categoryId,
            completedAt = completedAt
        )
    }

    fun SavedSummariesEntity.toFirestoreDto(): SavedSummaryFirestoreDto {
        return SavedSummaryFirestoreDto(
            scenarioId = scenarioId,
            date = date,
            status = status.name
        )
    }

    fun SavedSummaryFirestoreDto.toEntity(userId: String): SavedSummariesEntity {
        val outcome = try {
            OutcomeType.valueOf(status)
        } catch (e: Exception) {
            OutcomeType.SUCCESS
        }
        return SavedSummariesEntity(
            scenarioId = scenarioId,
            userId = userId,
            date = date,
            status = outcome
        )
    }

    fun ClaimedBookmarkXpEntity.toFirestoreDto(): ClaimedBookmarkXpFirestoreDto {
        return ClaimedBookmarkXpFirestoreDto(
            scenarioId = scenarioId,
            claimedAt = claimedAt
        )
    }

    fun ClaimedBookmarkXpFirestoreDto.toEntity(userId: String): ClaimedBookmarkXpEntity {
        return ClaimedBookmarkXpEntity(
            userId = userId,
            scenarioId = scenarioId,
            claimedAt = claimedAt
        )
    }

    fun AchievementEntity.toFirestoreDto(): AchievementFirestoreDto {
        return AchievementFirestoreDto(
            achievementId = achievementId,
            unlockedAt = System.currentTimeMillis(),
            isUnlocked = isUnlocked
        )
    }
}
