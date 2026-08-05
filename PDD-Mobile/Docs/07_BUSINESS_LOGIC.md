# Application Business Logic Specifications

This document specifies the exact business logic rules, calculations, algorithms, state management behaviors, language formatting rules, offline caching mechanisms, and validation criteria governing the RightsQuest application.

---

## Table of Contents
1. [XP & Experience Point Calculation](#1-xp--experience-point-calculation)
2. [Streak Calculation & Tracking](#2-streak-calculation--tracking)
3. [Progress Tracking & Literacy Score Percentage](#3-progress-tracking--literacy-score-percentage)
4. [Legal Rank Progression System](#4-legal-rank-progression-system)
5. [Bookmarking & Saved Summaries Logic](#5-bookmarking--saved-summaries-logic)
6. [Bilingual Language Engine (`LanguageEngine`)](#6-bilingual-language-engine-languageengine)
7. [Offline-First Architecture & Sync Rules](#7-offline-first-architecture--sync-rules)
8. [Form Input & System Validation Rules](#8-form-input--system-validation-rules)

---

## 1. XP & Experience Point Calculation

Experience points (XP) measure legal literacy growth and gamify user engagement.

### XP Award Values
| Action / Event | XP Award | Frequency | Trigger Location |
| :--- | :--- | :--- | :--- |
| **Scenario Completion** | **+100 XP** | Once per scenario completion | `ProgressRepository.completeScenario()` |
| **Bookmark Legal Summary** | **+20 XP** | Once per bookmarked summary | `ProgressRepository.saveSummary()` |

### Total XP Calculation Formula
$$\text{Total XP} = (\text{Distinct Completed Scenarios} \times 100) + (\text{Saved Summaries} \times 20)$$

* **Persistence:** Added directly to Room table `user_stats.totalXP` and synced to Firestore document `/users/{uid}.totalXP`.
* **Activity Log:** Inserts an activity entry into `recent_activities` (e.g., `Earned +100 XP ⚡` / `+100 XP பெற்றீர்கள் ⚡`).

---

## 2. Streak Calculation & Tracking

The daily streak encourages consistent learning habits.

### Streak Update Logic (`AchievementManager.updateStreak`)
* **Trigger:** Invoked whenever a user completes a scenario.
* **Timestamp Evaluation:**
  Let $T_{\text{last}}$ be the user's `lastActiveDate` timestamp and $T_{\text{now}}$ be current system timestamp.
  1. **Same Day Activity ($T_{\text{now}} - T_{\text{last}} < 24\text{ hrs}$ & Same Calendar Day):**
     * `currentStreak` remains unchanged.
  2. **Consecutive Day Activity (Next Calendar Day within 24–48 hrs):**
     * `currentStreak = currentStreak + 1`.
  3. **Lapsed Activity ($T_{\text{now}} - T_{\text{last}} > 48\text{ hrs}$):**
     * `currentStreak` resets to `1`.
* **Achievement Unlocking:** When `currentStreak >= 7`, unlocks the `seven_day_streak` achievement badge ("7-Day Warrior").

---

## 3. Progress Tracking & Literacy Score Percentage

The overall Legal Literacy Score reflects mastery of the app's legal scenario curriculum.

### Literacy Score Calculation Formula
$$\text{Literacy Score Percentage} = \min\left( \left( \frac{\text{Distinct Completed Scenarios}}{20} \right) \times 100,\, 100 \right)$$

* **Total Curriculum Base:** 20 Scenarios total (5 Rent + 5 Wage + 5 Consumer + 5 POSH).
* **Category Progress:**
  $$\text{Category Progress \%} = \left( \frac{\text{Completed Scenarios in Category}}{5} \right) \times 100$$

---

## 4. Legal Rank Progression System

User title ranks update dynamically based on the current Literacy Score Percentage (`LegalRank.fromPercentage()`).

| Literacy Score % | Rank Level | Title (English) | Title (Tamil) | Motivational Subtitle |
| :--- | :--- | :--- | :--- | :--- |
| **0% – 20%** | **Level 1** | **Legal Beginner** | சட்ட தொடக்கநிலை | "Keep Learning! / தொடர்ந்து கற்றுக்கொள்ளுங்கள்!" |
| **21% – 50%** | **Level 2** | **Rights Explorer** | உரிமை ஆய்வாளர் | "Great Effort! / சிறந்த முயற்சி!" |
| **51% – 80%** | **Level 3** | **Legal Advocate** | சட்ட ஆதரவாளர் | "Superb Work! / அற்புதமான பணி!" |
| **81% – 100%** | **Level 4** | **Justice Navigator** | நீதி வழிகாட்டி | "Legal Master! / சட்ட மாஸ்டர்!" |

### Rank Unlock Celebration
When `level > 1` and `percentage % 20 == 0`, `ScenarioPlayerScreen` triggers a new rank unlock banner alert during the completed stage.

---

## 5. Bookmarking & Saved Summaries Logic

Users can bookmark scenario recaps for offline reference.

### Bookmark Workflow
1. User reaches `SUMMARY` stage of a scenario.
2. User taps **Bookmark Summary** button.
3. `saveSummary()` checks if summary is already saved in Room `saved_summaries`.
4. If not saved:
   * Inserts record into `saved_summaries` table.
   * Rewards **+20 XP** to `user_stats`.
   * Inserts activity item `Bookmarked a legal summary 📚`.
   * Increments `summary_keeper` badge progress.
5. User can view all saved summaries in **Library Screen (Tab 2)**.
6. Tapping Delete Icon removes record from `saved_summaries` via `deleteSavedSummary()`.

---

## 6. Bilingual Language Engine (`LanguageEngine`)

The app dynamically renders content based on the selected language mode preference (`"en"`, `"ta"`, or `"both"`).

```kotlin
fun getLocalizedText(textEn: String?, textTa: String?, preferredLanguage: String): AnnotatedString {
    val en = textEn ?: ""
    val ta = textTa ?: ""
    return when (preferredLanguage.lowercase()) {
        "en" -> AnnotatedString(en.ifBlank { ta })
        "ta" -> AnnotatedString(ta.ifBlank { en })
        else -> { // "both" or "bilingual"
            if (en.isNotBlank() && ta.isNotBlank()) {
                buildAnnotatedString {
                    append(en)
                    append("\n")
                    withStyle(style = SpanStyle(fontSize = 12.sp)) {
                        append(ta)
                    }
                }
            } else if (en.isNotBlank()) AnnotatedString(en) else AnnotatedString(ta)
        }
    }
}
```

### Layout Stacking Rules (`"both"` Mode)
* English text line is rendered at normal font size (e.g. 16sp).
* Tamil text line is stacked directly beneath with a `4dp` vertical gap.
* Tamil text style uses `fontSize = 12.sp` (slightly smaller) to create visual hierarchy.

---

## 7. Offline-First Architecture & Sync Rules

RightsQuest is designed to function seamlessly in offline environments.

### Local Database Seeding
* On first app launch, `DatabaseVerifier` and `ScenarioSeedParser` parse JSON assets (`categories.json`, `legal_facts.json`, `scenarios_*.json`) and seed the Room SQLite database.
* All 20 scenarios, stages, choices, and summaries are stored locally in Room.

### Background Synchronization (`WorkManager`)
* A background sync worker (`SyncWorker`) runs every 24 hours (or when Wi-Fi becomes connected).
* Pushes unsynced completed scenarios, total XP, and streak counts from Room to Firestore.
* Pulls updated user metadata from Firestore if modified on another device.

### Guest User Fallback
* Guest users have all progress stored in local Room database.
* When a guest user registers or logs in, local progress is migrated to the authenticated user ID.

---

## 8. Form Input & System Validation Rules

### Auth Form Validation
1. **Full Name:** Must be non-blank (`name.trim().isNotEmpty()`).
2. **Email Address:** Must match email pattern regex (`Patterns.EMAIL_ADDRESS`).
3. **Password Length:** Minimum 6 characters requirement (`password.length >= 6`).
4. **Confirm Password:** Must match Password value exactly (`confirmPassword == password`).

### Onboarding Goal Selection
* Must have at least 1 goal chip selected (`selectedGoals.isNotEmpty()`) to enable "Get Started" CTA.

### Scenario Player Submission
* **Choice Selection:** The "Submit Answer" button is disabled until the user explicitly taps a `ChoiceCard` (`selectedChoiceId != null`).
