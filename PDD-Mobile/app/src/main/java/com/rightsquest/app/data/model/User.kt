package com.rightsquest.app.data.model

data class User(
    val userId: String,
    val name: String,
    val email: String,
    val preferredLanguage: String,
    val joinedDate: Long,
    val totalXP: Int,
    val currentStreak: Int,
    val lastActiveDate: Long,
)
