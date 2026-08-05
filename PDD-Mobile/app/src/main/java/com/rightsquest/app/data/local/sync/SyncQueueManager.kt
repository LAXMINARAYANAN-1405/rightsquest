package com.rightsquest.app.data.local.sync

import com.google.gson.Gson
import com.rightsquest.app.data.local.dao.SyncQueueDao
import com.rightsquest.app.data.local.entity.SyncQueueEntity
import com.rightsquest.app.data.local.model.SyncEntityType
import com.rightsquest.app.data.local.model.SyncOperationType
import com.rightsquest.app.data.local.model.SyncQueueStatus
import com.rightsquest.app.data.remote.firestore.sync.SyncManager
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncQueueManager @Inject constructor(
    private val syncQueueDao: SyncQueueDao,
    private val syncManager: SyncManager
) {
    private val gson = Gson()

    /**
     * Enqueue a pending sync operation to Room database with coalescing
     */
    suspend fun enqueue(
        userId: String,
        operationType: SyncOperationType,
        entityType: SyncEntityType,
        entityId: String,
        payloadMap: Map<String, Any?> = emptyMap()
    ): String {
        if (userId.isBlank()) return ""

        // Apply queue coalescing / deduplication rules before inserting new operation
        when (entityType) {
            SyncEntityType.SETTINGS, SyncEntityType.USER_PROFILE -> {
                // Keep latest pending operation for settings/user profile
                syncQueueDao.deletePendingForEntityType(userId, entityType.name)
            }
            SyncEntityType.SAVED_SUMMARY, SyncEntityType.CLAIMED_BOOKMARK_XP, SyncEntityType.ACHIEVEMENT -> {
                // Replace pending operation for the same entityId (scenarioId or achievementId)
                syncQueueDao.deletePendingForEntity(userId, entityType.name, entityId)
            }
            SyncEntityType.COMPLETED_SCENARIO -> {
                // Never coalesce scenario completions
            }
        }

        val jsonPayload = gson.toJson(payloadMap)
        val entity = SyncQueueEntity(
            queueId = UUID.randomUUID().toString(),
            userId = userId,
            operationType = operationType.name,
            entityType = entityType.name,
            entityId = entityId,
            payload = jsonPayload,
            createdAt = System.currentTimeMillis(),
            retryCount = 0,
            status = SyncQueueStatus.PENDING.name
        )

        syncQueueDao.insert(entity)

        // Schedule outbound WorkManager upload task
        syncManager.scheduleUploadSync()

        return entity.queueId
    }

    /**
     * Helper to enqueue a coalesced USER_PROFILE operation from a Room UserStatsEntity
     */
    suspend fun enqueueUserProfile(userStats: com.rightsquest.app.data.local.entity.UserStatsEntity) {
        val dto = with(com.rightsquest.app.data.remote.firestore.mapper.FirestoreMappers) {
            userStats.toFirestoreDto()
        }
        enqueue(
            userId = userStats.userId,
            operationType = SyncOperationType.UPDATE,
            entityType = SyncEntityType.USER_PROFILE,
            entityId = userStats.userId,
            payloadMap = mapOf(
                "userId" to dto.userId,
                "name" to dto.name,
                "email" to dto.email,
                "preferredLanguage" to dto.preferredLanguage,
                "joinedDate" to dto.joinedDate,
                "lastActiveDate" to dto.lastActiveDate,
                "totalXP" to dto.totalXP,
                "currentStreak" to dto.currentStreak,
                "longestStreak" to dto.longestStreak,
                "graceDaysUsed" to dto.graceDaysUsed
            )
        )
    }

    /**
     * Dequeue / delete a queue operation entry
     */
    suspend fun dequeue(queueId: String) {
        if (queueId.isNotBlank()) {
            syncQueueDao.delete(queueId)
        }
    }

    /**
     * Get pending operations for a user
     */
    suspend fun getPendingOperations(userId: String): List<SyncQueueEntity> {
        return syncQueueDao.getPending(userId)
    }

    /**
     * Observe pending operations reactive flow
     */
    fun observePendingOperations(userId: String): Flow<List<SyncQueueEntity>> {
        return syncQueueDao.observePending(userId)
    }

    /**
     * Mark an operation as currently processing
     */
    suspend fun markProcessing(queueId: String) {
        syncQueueDao.markProcessing(queueId)
    }

    /**
     * Mark an operation as successfully completed
     */
    suspend fun markCompleted(queueId: String) {
        syncQueueDao.markCompleted(queueId)
    }

    /**
     * Mark an operation as failed and increment retry count
     */
    suspend fun markFailed(queueId: String) {
        syncQueueDao.incrementRetry(queueId)
    }

    /**
     * Clean up completed operations from queue
     */
    suspend fun clearCompleted() {
        syncQueueDao.clearCompleted()
    }
}
