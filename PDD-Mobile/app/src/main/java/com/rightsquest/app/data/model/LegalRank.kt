package com.rightsquest.app.data.model

data class LegalRank(
    val percentage: Int,
    val titleEn: String,
    val titleTa: String,
    val level: Int,
    val labelEn: String,
    val labelTa: String
) {
    companion object {
        fun fromPercentage(percentage: Int): LegalRank {
            return when {
                percentage <= 20 -> LegalRank(
                    percentage = percentage,
                    titleEn = "Legal Beginner",
                    titleTa = "சட்ட தொடக்கநிலை",
                    level = 1,
                    labelEn = "Keep Learning!",
                    labelTa = "தொடர்ந்து கற்றுக்கொள்ளுங்கள்!"
                )
                percentage <= 50 -> LegalRank(
                    percentage = percentage,
                    titleEn = "Rights Explorer",
                    titleTa = "உரிமை ஆய்வாளர்",
                    level = 2,
                    labelEn = "Great Effort!",
                    labelTa = "சிறந்த முயற்சி!"
                )
                percentage <= 80 -> LegalRank(
                    percentage = percentage,
                    titleEn = "Legal Advocate",
                    titleTa = "சட்ட ஆதரவாளர்",
                    level = 3,
                    labelEn = "Superb Work!",
                    labelTa = "அற்புதமான பணி!"
                )
                else -> LegalRank(
                    percentage = percentage,
                    titleEn = "Justice Navigator",
                    titleTa = "நீதி வழிகாட்டி",
                    level = 4,
                    labelEn = "Legal Master!",
                    labelTa = "சட்ட மாஸ்டர்!"
                )
            }
        }
    }
}
