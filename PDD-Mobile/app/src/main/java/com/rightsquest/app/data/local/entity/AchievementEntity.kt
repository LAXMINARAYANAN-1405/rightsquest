package com.rightsquest.app.data.local.entity

import androidx.room.Entity

@Entity(
    tableName = "achievements",
    primaryKeys = ["userId", "achievementId"]
)
data class AchievementEntity(
    val userId: String,
    val achievementId: String,
    val titleEn: String,
    val titleTa: String,
    val descriptionEn: String,
    val descriptionTa: String,
    val isUnlocked: Boolean = false,
    val progress: Int = 0,
    val maxProgress: Int = 1,
    val badgeIcon: String
)
