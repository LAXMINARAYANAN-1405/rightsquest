package com.rightsquest.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rightsquest.app.data.local.entity.ScenarioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScenarioDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(scenario: ScenarioEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(scenarios: List<ScenarioEntity>)

    @Delete
    suspend fun delete(scenario: ScenarioEntity)

    @Query("SELECT * FROM scenarios")
    fun getAll(): Flow<List<ScenarioEntity>>

    @Query("SELECT COUNT(*) FROM scenarios")
    suspend fun count(): Int

    @androidx.room.Transaction
    @Query("SELECT * FROM scenarios LIMIT 1")
    suspend fun getFirstScenarioFullDataSync(): com.rightsquest.app.data.local.model.ScenarioFullData?

    @androidx.room.Transaction
    @Query("SELECT * FROM scenarios")
    suspend fun getAllScenarioFullDataSync(): List<com.rightsquest.app.data.local.model.ScenarioFullData>

    @androidx.room.Transaction
    @Query("SELECT * FROM scenarios WHERE id = :id LIMIT 1")
    fun getScenarioFullData(id: String): Flow<com.rightsquest.app.data.local.model.ScenarioFullData?>

    @Query("SELECT * FROM scenarios WHERE id = :id")
    fun getById(id: String): Flow<ScenarioEntity?>

    @Query("SELECT * FROM scenarios WHERE categoryId = :categoryId")
    fun getByCategory(categoryId: String): Flow<List<ScenarioEntity>>

    @Query("DELETE FROM scenarios")
    suspend fun deleteAll()
}
