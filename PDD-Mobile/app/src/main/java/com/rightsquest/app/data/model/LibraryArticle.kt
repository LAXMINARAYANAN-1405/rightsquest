package com.rightsquest.app.data.model

data class LibraryArticle(
    val articleId: String,
    val titleEn: String,
    val titleTa: String,
    val category: String,
    val bodyEn: String,
    val bodyTa: String,
    val isBookmarked: Boolean,
)
