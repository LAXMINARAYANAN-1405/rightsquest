package com.rightsquest.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rightsquest.app.data.local.entity.AchievementEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AchievementDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(achievement: AchievementEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(achievements: List<AchievementEntity>)

    @Query("SELECT * FROM achievements WHERE userId = :userId")
    fun observeAchievements(userId: String): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements WHERE userId = :userId")
    suspend fun getAchievementsSync(userId: String): List<AchievementEntity>

    @Query("SELECT * FROM achievements WHERE userId = :userId AND achievementId = :achievementId LIMIT 1")
    suspend fun getAchievementSync(userId: String, achievementId: String): AchievementEntity?

    @Query("UPDATE achievements SET progress = :progress, isUnlocked = :isUnlocked WHERE userId = :userId AND achievementId = :achievementId")
    suspend fun updateProgress(userId: String, achievementId: String, progress: Int, isUnlocked: Boolean)

    @Query("DELETE FROM achievements WHERE userId = :userId")
    suspend fun deleteAchievements(userId: String)
}
