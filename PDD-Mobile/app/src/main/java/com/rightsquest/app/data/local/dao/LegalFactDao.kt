package com.rightsquest.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rightsquest.app.data.local.entity.LegalFactEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LegalFactDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(fact: LegalFactEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(facts: List<LegalFactEntity>)

    @Delete
    suspend fun delete(fact: LegalFactEntity)

    @Query("SELECT COUNT(*) FROM legal_facts")
    suspend fun count(): Int

    @Query("SELECT * FROM legal_facts")
    fun getAll(): Flow<List<LegalFactEntity>>

    @Query("SELECT * FROM legal_facts WHERE categoryId = :categoryId")
    fun getByCategory(categoryId: String): Flow<List<LegalFactEntity>>

    @Query("SELECT * FROM legal_facts WHERE categoryId = :categoryId ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomByCategory(categoryId: String): LegalFactEntity?

    @Query("DELETE FROM legal_facts")
    suspend fun deleteAll()
}
