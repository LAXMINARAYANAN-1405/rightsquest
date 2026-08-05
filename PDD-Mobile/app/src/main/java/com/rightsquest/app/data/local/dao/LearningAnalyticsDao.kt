package com.rightsquest.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rightsquest.app.data.local.entity.LearningAnalyticsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LearningAnalyticsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: LearningAnalyticsEntity)

    @Query("SELECT * FROM learning_analytics WHERE userId = :userId ORDER BY timestamp DESC")
    fun getEventsForUser(userId: String): Flow<List<LearningAnalyticsEntity>>

    @Query("SELECT * FROM learning_analytics WHERE userId = :userId AND eventType = :eventType")
    suspend fun getEventsByType(userId: String, eventType: String): List<LearningAnalyticsEntity>

    @Query("DELETE FROM learning_analytics WHERE userId = :userId")
    suspend fun deleteEventsForUser(userId: String)
}
