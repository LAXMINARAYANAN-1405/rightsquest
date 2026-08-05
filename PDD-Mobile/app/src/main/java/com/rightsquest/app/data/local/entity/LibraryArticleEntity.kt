package com.rightsquest.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "library_articles")
data class LibraryArticleEntity(
    @PrimaryKey val articleId: String,
    val titleEn: String,
    val titleTa: String,
    val category: String,
    val bodyEn: String,
    val bodyTa: String,
    val isBookmarked: Boolean,
)
