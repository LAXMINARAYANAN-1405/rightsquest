package com.rightsquest.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.rightsquest.app.data.model.OutcomeType
import com.rightsquest.app.data.model.ScenarioStageType

@Entity(
    tableName = "scenario_stages",
    foreignKeys = [
        ForeignKey(
            entity = ScenarioEntity::class,
            parentColumns = ["id"],
            childColumns = ["scenarioId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["scenarioId"])
    ]
)
data class ScenarioStageEntity(
    @PrimaryKey val stageId: String, // format: "scenarioId-localStageId"
    val scenarioId: String,
    val localStageId: String, // e.g. "start", "outcome_success", "final_summary"
    val type: ScenarioStageType,
    val titleEn: String,
    val titleTa: String,
    val textEn: String,
    val textTa: String,
    val outcomeType: OutcomeType?
)
