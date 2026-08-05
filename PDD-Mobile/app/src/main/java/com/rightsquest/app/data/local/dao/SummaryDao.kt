package com.rightsquest.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rightsquest.app.data.local.entity.SummaryDataEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SummaryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(summary: SummaryDataEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(summaries: List<SummaryDataEntity>)

    @Delete
    suspend fun delete(summary: SummaryDataEntity)

    @Query("SELECT COUNT(*) FROM summary_data")
    suspend fun count(): Int

    @Query("SELECT * FROM summary_data WHERE scenarioId = :scenarioId LIMIT 1")
    fun getByScenario(scenarioId: String): Flow<SummaryDataEntity?>

    @Query("SELECT * FROM summary_data WHERE scenarioId = :scenarioId LIMIT 1")
    suspend fun getByScenarioSync(scenarioId: String): SummaryDataEntity?

    @Query("DELETE FROM summary_data")
    suspend fun deleteAll()
}
