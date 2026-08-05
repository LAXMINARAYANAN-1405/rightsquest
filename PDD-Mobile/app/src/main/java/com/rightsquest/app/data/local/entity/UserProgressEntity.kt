package com.rightsquest.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_progress")
data class UserProgressEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val moduleId: String,
    val completedLessonsJson: String,
    val quizScore: Int,
    val isCompleted: Boolean,
    val lastAccessed: Long,
    val xpEarned: Int,
)
