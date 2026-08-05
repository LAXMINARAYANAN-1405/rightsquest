package com.rightsquest.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rightsquest.app.data.local.entity.UserStatsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserStatsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(stats: UserStatsEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfNotExists(stats: UserStatsEntity)

    @Query("SELECT * FROM user_stats WHERE userId = :userId LIMIT 1")
    fun observeUserStats(userId: String): Flow<UserStatsEntity?>

    @Query("SELECT * FROM user_stats WHERE userId = :userId LIMIT 1")
    suspend fun getUserStats(userId: String): UserStatsEntity?

    @Query("UPDATE user_stats SET xp = xp + :xpDelta WHERE userId = :userId")
    suspend fun updateXpInternal(userId: String, xpDelta: Int): Int

    @androidx.room.Transaction
    suspend fun addXp(userId: String, xpDelta: Int) {
        val existing = getUserStats(userId)
        if (existing == null) {
            val newStats = UserStatsEntity(
                userId = userId,
                xp = xpDelta,
                currentStreak = 0,
                longestStreak = 0,
                lastActiveTimestamp = System.currentTimeMillis()
            )
            insert(newStats)
        } else {
            updateXpInternal(userId, xpDelta)
        }
    }

    @androidx.room.Transaction
    suspend fun ensureUserStatsExists(
        userId: String,
        defaultXp: Int = 0,
        defaultStreak: Int = 0
    ): UserStatsEntity {
        val existing = getUserStats(userId)
        if (existing == null) {
            val newStats = UserStatsEntity(
                userId = userId,
                xp = defaultXp,
                currentStreak = defaultStreak,
                longestStreak = defaultStreak,
                lastActiveTimestamp = System.currentTimeMillis()
            )
            insert(newStats)
            return newStats
        }
        return existing
    }

    @Query("DELETE FROM user_stats WHERE userId = :userId")
    suspend fun deleteStats(userId: String)
}
