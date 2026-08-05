package com.rightsquest.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "choices",
    foreignKeys = [
        ForeignKey(
            entity = ScenarioStageEntity::class,
            parentColumns = ["stageId"],
            childColumns = ["stageId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["stageId"])
    ]
)
data class ChoiceEntity(
    @PrimaryKey val choiceId: String, // format: "stageId-localChoiceId"
    val stageId: String,
    val localChoiceId: String, // e.g. "c1", "c2", "c_summary"
    val textEn: String,
    val textTa: String,
    val nextStageId: String // references target localStageId (e.g. "outcome_success", "final_summary")
)
