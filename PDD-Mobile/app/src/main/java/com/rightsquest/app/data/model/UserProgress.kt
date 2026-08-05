package com.rightsquest.app.data.model

data class UserProgress(
    val userId: String,
    val moduleId: String,
    val completedLessons: List<String>,
    val quizScore: Int,
    val isCompleted: Boolean,
    val lastAccessed: Long,
    val xpEarned: Int,
)
