package com.rightsquest.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rightsquest.app.data.local.entity.SavedSummariesEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedSummaryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(savedSummary: SavedSummariesEntity)

    @Query("SELECT * FROM saved_summaries WHERE userId = :userId ORDER BY date DESC")
    fun getSavedSummaries(userId: String): Flow<List<SavedSummariesEntity>>

    @Query("SELECT * FROM saved_summaries WHERE userId = :userId AND scenarioId = :scenarioId LIMIT 1")
    fun getSavedSummary(userId: String, scenarioId: String): Flow<SavedSummariesEntity?>

    @Query("DELETE FROM saved_summaries WHERE userId = :userId AND scenarioId = :scenarioId")
    suspend fun deleteSavedSummary(userId: String, scenarioId: String)
}
