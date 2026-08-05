package com.rightsquest.app.data.remote.firestore.dto

import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class CompletedScenarioFirestoreDto(
    val scenarioId: String = "",
    val categoryId: String = "",
    val completedAt: Long = System.currentTimeMillis(),
    val exploredChoicesCount: Int = 0,
    val retryCount: Int = 0
)
