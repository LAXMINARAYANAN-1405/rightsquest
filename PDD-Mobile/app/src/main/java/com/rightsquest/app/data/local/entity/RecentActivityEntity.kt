package com.rightsquest.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recent_activity")
data class RecentActivityEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String,
    val activityType: String, // e.g. "scenario_completed", "xp_gained", "achievement_unlocked", "summary_saved", "streak_milestone", "streak_grace"
    val titleEn: String,
    val titleTa: String,
    val timestamp: Long
)
