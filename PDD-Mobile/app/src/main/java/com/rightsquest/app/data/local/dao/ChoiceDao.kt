package com.rightsquest.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rightsquest.app.data.local.entity.ChoiceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChoiceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(choice: ChoiceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(choices: List<ChoiceEntity>)

    @Delete
    suspend fun delete(choice: ChoiceEntity)

    @Query("SELECT COUNT(*) FROM choices")
    suspend fun count(): Int

    @Query("SELECT * FROM choices WHERE stageId = :stageId")
    fun getByStage(stageId: String): Flow<List<ChoiceEntity>>

    @Query("SELECT * FROM choices WHERE stageId = :stageId")
    suspend fun getByStageSync(stageId: String): List<ChoiceEntity>

    @Query("DELETE FROM choices")
    suspend fun deleteAll()
}
