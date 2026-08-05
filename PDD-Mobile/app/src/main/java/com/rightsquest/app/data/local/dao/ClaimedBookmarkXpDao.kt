package com.rightsquest.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rightsquest.app.data.local.entity.ClaimedBookmarkXpEntity

@Dao
interface ClaimedBookmarkXpDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ClaimedBookmarkXpEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM claimed_bookmark_xp WHERE userId = :userId AND scenarioId = :scenarioId LIMIT 1)")
    suspend fun isXpClaimed(userId: String, scenarioId: String): Boolean

    @Query("SELECT COUNT(*) FROM claimed_bookmark_xp WHERE userId = :userId")
    suspend fun getClaimedCount(userId: String): Int

    @Query("DELETE FROM claimed_bookmark_xp WHERE userId = :userId")
    suspend fun clearClaimedXp(userId: String)
}
