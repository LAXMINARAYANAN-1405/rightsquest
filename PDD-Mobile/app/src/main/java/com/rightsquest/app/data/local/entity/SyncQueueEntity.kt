package com.rightsquest.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "sync_queue",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["status"]),
        Index(value = ["createdAt"])
    ]
)
data class SyncQueueEntity(
    @PrimaryKey val queueId: String = UUID.randomUUID().toString(),
    val userId: String,
    val operationType: String, // CREATE, UPDATE, DELETE
    val entityType: String,    // COMPLETED_SCENARIO, SAVED_SUMMARY, CLAIMED_BOOKMARK_XP, ACHIEVEMENT, USER_PROFILE, SETTINGS
    val entityId: String,
    val payload: String,       // JSON serialized payload
    val createdAt: Long = System.currentTimeMillis(),
    val retryCount: Int = 0,
    val status: String = "PENDING" // PENDING, PROCESSING, COMPLETED, FAILED
)
