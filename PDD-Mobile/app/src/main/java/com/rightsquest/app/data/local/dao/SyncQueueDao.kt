package com.rightsquest.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.rightsquest.app.data.local.entity.SyncQueueEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SyncQueueDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SyncQueueEntity)

    @Update
    suspend fun update(entity: SyncQueueEntity)

    @Query("DELETE FROM sync_queue WHERE queueId = :queueId")
    suspend fun delete(queueId: String)

    @Query("SELECT * FROM sync_queue WHERE userId = :userId AND status IN ('PENDING', 'FAILED') ORDER BY createdAt ASC")
    suspend fun getPending(userId: String): List<SyncQueueEntity>

    @Query("SELECT * FROM sync_queue WHERE userId = :userId AND status IN ('PENDING', 'FAILED') ORDER BY createdAt ASC")
    fun observePending(userId: String): Flow<List<SyncQueueEntity>>

    @Query("UPDATE sync_queue SET status = 'PROCESSING' WHERE queueId = :queueId")
    suspend fun markProcessing(queueId: String)

    @Query("UPDATE sync_queue SET status = 'COMPLETED' WHERE queueId = :queueId")
    suspend fun markCompleted(queueId: String)

    @Query("UPDATE sync_queue SET status = 'FAILED', retryCount = retryCount + 1 WHERE queueId = :queueId")
    suspend fun incrementRetry(queueId: String)

    @Query("DELETE FROM sync_queue WHERE status = 'COMPLETED'")
    suspend fun clearCompleted()

    @Query("DELETE FROM sync_queue WHERE userId = :userId AND entityType = :entityType AND status IN ('PENDING', 'FAILED')")
    suspend fun deletePendingForEntityType(userId: String, entityType: String)

    @Query("DELETE FROM sync_queue WHERE userId = :userId AND entityType = :entityType AND entityId = :entityId AND status IN ('PENDING', 'FAILED')")
    suspend fun deletePendingForEntity(userId: String, entityType: String, entityId: String)

    @Query("DELETE FROM sync_queue WHERE userId = :userId")
    suspend fun clearForUser(userId: String)
}
