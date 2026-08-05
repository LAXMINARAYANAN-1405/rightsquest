package com.rightsquest.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.rightsquest.app.data.model.OutcomeType

@Entity(
    tableName = "saved_summaries",
    indices = [
        Index(value = ["userId"])
    ]
)
data class SavedSummariesEntity(
    @PrimaryKey val scenarioId: String,
    val userId: String,
    val date: String,
    val status: OutcomeType
)
