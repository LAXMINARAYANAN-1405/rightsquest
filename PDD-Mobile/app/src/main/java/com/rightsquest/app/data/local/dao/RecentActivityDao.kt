package com.rightsquest.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rightsquest.app.data.local.entity.RecentActivityEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecentActivityDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(activity: RecentActivityEntity)

    @Query("SELECT * FROM recent_activity WHERE userId = :userId ORDER BY timestamp DESC LIMIT 20")
    fun observeRecentActivities(userId: String): Flow<List<RecentActivityEntity>>

    @Query("DELETE FROM recent_activity WHERE userId = :userId")
    suspend fun clearActivities(userId: String)
}
