package com.rightsquest.app.data.local.entity

import androidx.room.Entity

@Entity(
    tableName = "claimed_bookmark_xp",
    primaryKeys = ["userId", "scenarioId"]
)
data class ClaimedBookmarkXpEntity(
    val userId: String,
    val scenarioId: String,
    val claimedAt: Long = System.currentTimeMillis()
)
