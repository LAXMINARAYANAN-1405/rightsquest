package com.rightsquest.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rightsquest.app.data.local.entity.CompletedScenariosEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(progress: CompletedScenariosEntity)

    @Query("SELECT * FROM completed_scenarios WHERE userId = :userId")
    fun getCompletedScenarios(userId: String): Flow<List<CompletedScenariosEntity>>

    @Query("SELECT scenarioId FROM completed_scenarios WHERE userId = :userId")
    fun getCompletedScenarioIds(userId: String): Flow<List<String>>

    @Query("SELECT * FROM completed_scenarios WHERE userId = :userId AND categoryId = :categoryId")
    fun getCompletedScenariosByCategory(userId: String, categoryId: String): Flow<List<CompletedScenariosEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM completed_scenarios WHERE userId = :userId AND scenarioId = :scenarioId LIMIT 1)")
    fun isScenarioCompleted(userId: String, scenarioId: String): Flow<Boolean>

    @Query("DELETE FROM completed_scenarios WHERE userId = :userId AND scenarioId = :scenarioId")
    suspend fun deleteCompletedScenario(userId: String, scenarioId: String)

    @Query("DELETE FROM completed_scenarios WHERE userId = :userId")
    suspend fun clearProgress(userId: String)
}
