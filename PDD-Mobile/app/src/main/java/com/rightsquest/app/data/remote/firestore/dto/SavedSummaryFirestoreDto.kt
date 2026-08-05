package com.rightsquest.app.data.remote.firestore.dto

import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class SavedSummaryFirestoreDto(
    val scenarioId: String = "",
    val date: String = "",
    val status: String = "SUCCESS"
)
