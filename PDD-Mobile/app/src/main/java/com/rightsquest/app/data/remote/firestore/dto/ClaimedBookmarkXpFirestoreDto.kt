package com.rightsquest.app.data.remote.firestore.dto

import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class ClaimedBookmarkXpFirestoreDto(
    val scenarioId: String = "",
    val claimedAt: Long = System.currentTimeMillis()
)
