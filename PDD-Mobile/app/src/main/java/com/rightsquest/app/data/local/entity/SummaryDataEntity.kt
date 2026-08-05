package com.rightsquest.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "summary_data",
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
data class SummaryDataEntity(
    @PrimaryKey val scenarioId: String,
    val situationEn: String,
    val situationTa: String,
    val meaningEn: String?,
    val meaningTa: String?,
    val actionsEn: List<String>,
    val actionsTa: List<String>,
    val documentsEn: List<String>,
    val documentsTa: List<String>
)
