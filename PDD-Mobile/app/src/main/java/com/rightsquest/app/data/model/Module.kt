package com.rightsquest.app.data.model

data class Module(
    val moduleId: String,
    val titleEn: String,
    val titleTa: String,
    val category: String,
    val difficulty: String,
    val isLocked: Boolean,
    val lessons: List<Lesson>,
    val totalXP: Int,
)
