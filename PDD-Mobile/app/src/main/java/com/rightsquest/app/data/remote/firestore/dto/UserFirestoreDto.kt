package com.rightsquest.app.data.remote.firestore.dto

import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class UserSettingsDto(
    val darkMode: Boolean? = null,
    val learningGoals: String = "",
    val lastUpdated: Long = System.currentTimeMillis()
)

@IgnoreExtraProperties
data class UserFirestoreDto(
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val preferredLanguage: String = "en",
    val joinedDate: Long = System.currentTimeMillis(),
    val lastActiveDate: Long = System.currentTimeMillis(),
    val totalXP: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val graceDaysUsed: Int = 0,
    val settings: UserSettingsDto? = null
)
