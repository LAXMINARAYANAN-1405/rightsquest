package com.rightsquest.app.data.model

data class Lesson(
    val lessonId: String,
    val moduleId: String,
    val type: String,
    val contentEn: String,
    val contentTa: String,
    val options: List<String>? = null,
    val correctAnswer: Int? = null,
    val explanation: String? = null,
)
