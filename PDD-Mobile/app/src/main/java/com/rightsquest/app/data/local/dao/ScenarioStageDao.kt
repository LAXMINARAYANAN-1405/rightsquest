package com.rightsquest.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rightsquest.app.data.local.entity.ScenarioStageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScenarioStageDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(stage: ScenarioStageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(stages: List<ScenarioStageEntity>)

    @Delete
    suspend fun delete(stage: ScenarioStageEntity)

    @Query("SELECT COUNT(*) FROM scenario_stages")
    suspend fun count(): Int

    @Query("SELECT * FROM scenario_stages WHERE scenarioId = :scenarioId")
    fun getByScenario(scenarioId: String): Flow<List<ScenarioStageEntity>>

    @Query("SELECT * FROM scenario_stages WHERE scenarioId = :scenarioId AND localStageId = :localStageId LIMIT 1")
    fun getStage(scenarioId: String, localStageId: String): Flow<ScenarioStageEntity?>

    @Query("SELECT * FROM scenario_stages WHERE scenarioId = :scenarioId AND localStageId = :localStageId LIMIT 1")
    suspend fun getStageSync(scenarioId: String, localStageId: String): ScenarioStageEntity?

    @Query("DELETE FROM scenario_stages")
    suspend fun deleteAll()
}
