package com.rightsquest.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "lessons",
    foreignKeys = [
        ForeignKey(
            entity = ModuleEntity::class,
            parentColumns = ["moduleId"],
            childColumns = ["moduleId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("moduleId")],
)
data class LessonEntity(
    @PrimaryKey val lessonId: String,
    val moduleId: String,
    val type: String,
    val contentEn: String,
    val contentTa: String,
    val optionsJson: String?,
    val correctAnswer: Int?,
    val explanation: String?,
    val orderIndex: Int,
)
