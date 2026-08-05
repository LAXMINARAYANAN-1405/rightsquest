package com.rightsquest.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "scenarios",
    foreignKeys = [
        ForeignKey(
            entity = LawCategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["categoryId"])
    ]
)
data class ScenarioEntity(
    @PrimaryKey val id: String,
    val categoryId: String,
    val titleEn: String,
    val titleTa: String
)
