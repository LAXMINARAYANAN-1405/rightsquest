package com.rightsquest.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.rightsquest.app.data.local.entity.LawCategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LawCategoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: LawCategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<LawCategoryEntity>)

    @Update
    suspend fun update(category: LawCategoryEntity)

    @Delete
    suspend fun delete(category: LawCategoryEntity)

    @Query("SELECT COUNT(*) FROM law_categories")
    suspend fun count(): Int

    @Query("SELECT * FROM law_categories")
    fun getAll(): Flow<List<LawCategoryEntity>>

    @androidx.room.Transaction
    @Query("SELECT * FROM law_categories")
    fun getLawsWithScenarios(): Flow<List<com.rightsquest.app.data.local.model.LawWithScenarios>>

    @Query("SELECT * FROM law_categories WHERE id = :id")
    fun getById(id: String): Flow<LawCategoryEntity?>

    @Query("DELETE FROM law_categories")
    suspend fun deleteAll()
}
