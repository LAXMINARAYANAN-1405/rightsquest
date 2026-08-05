package com.rightsquest.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rightsquest.app.data.local.entity.ModuleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ModuleDao {
    @Query("SELECT * FROM modules ORDER BY orderIndex ASC")
    fun observeAll(): Flow<List<ModuleEntity>>

    @Query("SELECT * FROM modules WHERE moduleId = :moduleId LIMIT 1")
    suspend fun getById(moduleId: String): ModuleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(modules: List<ModuleEntity>)
}
