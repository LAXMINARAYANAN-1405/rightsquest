package com.rightsquest.app.ui.onboarding

/**
 * Frontend PRD Screen 03 — 6 goal chips.
 * Title shown in user's chosen language; description always English.
 */
data class OnboardingGoal(
    val id: String,
    val emoji: String,
    val titleEn: String,
    val titleTa: String,
    val descriptionEn: String,
)

val onboardingGoals = listOf(
    OnboardingGoal(
        id = "fundamental_rights",
        emoji = "🏛️",
        titleEn = "Fundamental rights",
        titleTa = "அடிப்படை உரிமைகள்",
        descriptionEn = "Constitutional rights Articles 12–35",
    ),
    OnboardingGoal(
        id = "consumer",
        emoji = "🛒",
        titleEn = "Consumer protection",
        titleTa = "நுகர்வோர் பாதுகாப்பு",
        descriptionEn = "Consumer Protection Act 2019",
    ),
    OnboardingGoal(
        id = "arrest",
        emoji = "👮",
        titleEn = "Rights during arrest",
        titleTa = "கைது உரிமைகள்",
        descriptionEn = "Police interaction & arrest procedures",
    ),
    OnboardingGoal(
        id = "rti",
        emoji = "📋",
        titleEn = "Right to Information",
        titleTa = "தகவல் அறியும் உரிமை",
        descriptionEn = "RTI Act 2005",
    ),
    OnboardingGoal(
        id = "labour",
        emoji = "💼",
        titleEn = "Labour rights",
        titleTa = "தொழிலாளர் உரிமைகள்",
        descriptionEn = "Minimum wages & workplace safety",
    ),
    OnboardingGoal(
        id = "general",
        emoji = "⚖️",
        titleEn = "General legal literacy",
        titleTa = "பொது சட்ட அறிவு",
        descriptionEn = "Everyday legal awareness",
    ),
)
