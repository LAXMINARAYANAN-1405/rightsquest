package com.rightsquest.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "legal_facts")
data class LegalFactEntity(
    @PrimaryKey val id: String, // e.g. "rent-1"
    val categoryId: String, // e.g. "rent-law"
    val textEn: String,
    val textTa: String,
    val sourceEn: String?,
    val sourceTa: String?
)
