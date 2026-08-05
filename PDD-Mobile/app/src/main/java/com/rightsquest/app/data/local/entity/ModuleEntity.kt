package com.rightsquest.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "modules")
data class ModuleEntity(
    @PrimaryKey val moduleId: String,
    val titleEn: String,
    val titleTa: String,
    val category: String,
    val difficulty: String,
    val isLocked: Boolean,
    val totalXP: Int,
    val orderIndex: Int,
)
