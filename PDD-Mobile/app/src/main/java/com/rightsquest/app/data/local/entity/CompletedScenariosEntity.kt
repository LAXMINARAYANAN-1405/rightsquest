package com.rightsquest.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "completed_scenarios",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["scenarioId"])
    ]
)
data class CompletedScenariosEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String,
    val scenarioId: String,
    val categoryId: String,
    val completedAt: Long
)
