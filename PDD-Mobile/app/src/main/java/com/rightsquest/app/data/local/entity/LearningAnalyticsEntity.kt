package com.rightsquest.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "learning_analytics",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["scenarioId"])
    ]
)
data class LearningAnalyticsEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val userId: String,
    val scenarioId: String,
    val categoryId: String,
    val eventType: String, // "WRONG_CHOICE", "LOSS_OUTCOME", "SCENARIO_COMPLETED"
    val choiceId: String? = null,
    val retryCount: Int = 0,
    val completionTimeMs: Long = 0L,
    val timestamp: Long = System.currentTimeMillis()
)
