package com.rightsquest.app.data.remote.firestore.dto

import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class AchievementFirestoreDto(
    val achievementId: String = "",
    val unlockedAt: Long = System.currentTimeMillis(),
    val isUnlocked: Boolean = true
)
