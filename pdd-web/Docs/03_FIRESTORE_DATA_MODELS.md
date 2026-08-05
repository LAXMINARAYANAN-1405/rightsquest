# Firestore & Database Specifications

This document documents the database models, collections, documents, fields, local storage entities, read/write patterns, seed datasets, and security rules for the RightsQuest application.

---

## 1. Firebase Firestore Architecture

The cloud database uses Google Cloud Firestore for profile persistence, progress synchronization, and cross-device state management.

### Primary Collection: `users`
* **Collection Path:** `/users`
* **Document ID:** `{userId}` (Firebase Auth UID)

#### Document Field Schema
| Field Name | Data Type | Nullable | Description / Constraints |
| :--- | :--- | :--- | :--- |
| `userId` | `String` | No | Unique Firebase Authentication UID. Matches document key. |
| `name` | `String` | No | User's full display name provided during registration or Google Sign-In. |
| `email` | `String` | No | User's primary email address. |
| `preferredLanguage` | `String` | No | Language mode preference (`"en"`, `"ta"`, or `"both"`). Default: `"en"`. |
| `joinedDate` | `Long` (Timestamp) | No | Unix timestamp (epoch ms) of user account creation. |
| `totalXP` | `Int` | No | Cumulative experience points earned across all scenarios (+100 XP) and bookmarks (+20 XP). |
| `currentStreak` | `Int` | No | Consecutive active days counter. Incremented on daily completions. |
| `lastActiveDate` | `Long` (Timestamp) | No | Unix timestamp of most recent app session activity. |

---

## 2. Cloud Synchronization Sub-Collections

For web application parity, user completions and bookmarks mirror to sub-collections under each user document.

### Sub-Collection: `/users/{userId}/completed_scenarios`
* **Document ID:** `{scenarioId}` (e.g. `rent_1`, `wage_unpaid_salary`)
* **Fields:**
  * `scenarioId`: `String` — Scenario identifier.
  * `categoryId`: `String` — Law category (`rent-law`, `wage-law`, `consumer-protection-act`, `posh-act`).
  * `completedAt`: `Timestamp` — Completion timestamp.
  * `exploredChoicesCount`: `Int` — Number of choices explored prior to reaching success.
  * `retryCount`: `Int` — Total retries taken during session.

### Sub-Collection: `/users/{userId}/saved_summaries`
* **Document ID:** `{summaryId}`
* **Fields:**
  * `id`: `String` — Unique summary record UUID.
  * `scenarioId`: `String` — Associated scenario ID.
  * `date`: `String` — ISO8601 UTC timestamp string (`yyyy-MM-dd'T'HH:mm:ss'Z'`).
  * `status`: `String` — Outcome status (`"SUCCESS"`).

---

## 3. Local Database Entities (`RightsQuestDatabase` - 16 Entities)

The local SQLite caching layer maintains offline availability. All 16 entities in the Android database are defined below:

```mermaid
erDiagram
    UserStatsEntity ||--o{ CompletedScenariosEntity : tracks
    UserStatsEntity ||--o{ SavedSummariesEntity : bookmarks
    UserStatsEntity ||--o{ AchievementEntity : unlocks
    UserStatsEntity ||--o{ RecentActivityEntity : logs
    ScenarioEntity ||--|{ ScenarioStageEntity : contains
    ScenarioStageEntity ||--|{ ChoiceEntity : branches
    ScenarioEntity ||--|| SummaryDataEntity : includes
    LawCategoryEntity ||--o{ ScenarioEntity : categorizes
    LawCategoryEntity ||--o{ LegalFactEntity : references
    ModuleEntity ||--o{ LessonEntity : structures
```

### Complete Schema Inventory (16 Entities)

#### 1. `UserStatsEntity` (`user_stats`)
```kotlin
@Entity(tableName = "user_stats")
data class UserStatsEntity(
    @PrimaryKey val userId: String,
    val totalXP: Int = 0,
    val currentStreak: Int = 0,
    val lastActiveDate: Long = 0L
)
```

#### 2. `CompletedScenariosEntity` (`completed_scenarios`)
```kotlin
@Entity(
    tableName = "completed_scenarios",
    primaryKeys = ["userId", "scenarioId"]
)
data class CompletedScenariosEntity(
    val userId: String,
    val scenarioId: String,
    val categoryId: String,
    val completedAt: Long
)
```

#### 3. `SavedSummariesEntity` (`saved_summaries`)
```kotlin
@Entity(tableName = "saved_summaries")
data class SavedSummariesEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val scenarioId: String,
    val date: String,
    val status: OutcomeType // SUCCESS, LOSS, WARNING
)
```

#### 4. `ScenarioEntity` (`scenarios`)
```kotlin
@Entity(tableName = "scenarios")
data class ScenarioEntity(
    @PrimaryKey val id: String,
    val categoryId: String,
    val titleEn: String,
    val titleTa: String
)
```

#### 5. `ScenarioStageEntity` (`scenario_stages`)
```kotlin
@Entity(tableName = "scenario_stages")
data class ScenarioStageEntity(
    @PrimaryKey val stageId: String, // Format: "$scenarioId-$localStageId"
    val scenarioId: String,
    val localStageId: String,
    val type: ScenarioStageType, // CONTEXT, OUTCOME, SUMMARY
    val titleEn: String,
    val titleTa: String,
    val textEn: String,
    val textTa: String,
    val outcomeType: OutcomeType? // SUCCESS, LOSS, WARNING
)
```

#### 6. `ChoiceEntity` (`scenario_choices`)
```kotlin
@Entity(tableName = "scenario_choices")
data class ChoiceEntity(
    @PrimaryKey val choiceId: String, // Format: "$stageId-$localChoiceId"
    val stageId: String,
    val localChoiceId: String,
    val textEn: String,
    val textTa: String,
    val nextStageId: String // Target local stage ID (e.g. "outcome_success")
)
```

#### 7. `SummaryDataEntity` (`summary_data`)
```kotlin
@Entity(tableName = "summary_data")
data class SummaryDataEntity(
    @PrimaryKey val scenarioId: String,
    val situationEn: String,
    val situationTa: String,
    val meaningEn: String?,
    val meaningTa: String?,
    val actionsEn: List<String>,
    val actionsTa: List<String>,
    val documentsEn: List<String>,
    val documentsTa: List<String>
)
```

#### 8. `AchievementEntity` (`achievements`)
```kotlin
@Entity(
    tableName = "achievements",
    primaryKeys = ["userId", "achievementId"]
)
data class AchievementEntity(
    val userId: String,
    val achievementId: String,
    val titleEn: String,
    val titleTa: String,
    val descriptionEn: String,
    val descriptionTa: String,
    val currentProgress: Int = 0,
    val maxProgress: Int = 1,
    val isUnlocked: Boolean = false,
    val unlockedAt: Long? = null,
    val badgeIcon: String = "🏆"
)
```

#### 9. `RecentActivityEntity` (`recent_activities`)
```kotlin
@Entity(tableName = "recent_activities")
data class RecentActivityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val activityType: String, // "scenario_completed", "xp_gained", "summary_saved"
    val titleEn: String,
    val titleTa: String,
    val timestamp: Long
)
```

#### 10. `LawCategoryEntity` (`law_categories`)
```kotlin
@Entity(tableName = "law_categories")
data class LawCategoryEntity(
    @PrimaryKey val id: String,
    val titleEn: String,
    val titleTa: String,
    val descriptionEn: String,
    val descriptionTa: String,
    val icon: String
)
```

#### 11. `LegalFactEntity` (`legal_facts`)
```kotlin
@Entity(tableName = "legal_facts")
data class LegalFactEntity(
    @PrimaryKey val id: String,
    val categoryId: String,
    val textEn: String,
    val textTa: String,
    val sourceEn: String?,
    val sourceTa: String?
)
```

#### 12. `LessonEntity` (`lessons`)
```kotlin
@Entity(tableName = "lessons")
data class LessonEntity(
    @PrimaryKey val id: String,
    val moduleId: String,
    val titleEn: String,
    val titleTa: String,
    val contentEn: String,
    val contentTa: String,
    val orderIndex: Int
)
```

#### 13. `LibraryArticleEntity` (`library_articles`)
```kotlin
@Entity(tableName = "library_articles")
data class LibraryArticleEntity(
    @PrimaryKey val id: String,
    val categoryId: String,
    val titleEn: String,
    val titleTa: String,
    val summaryEn: String,
    val summaryTa: String,
    val contentEn: String,
    val contentTa: String
)
```

#### 14. `ModuleEntity` (`modules`)
```kotlin
@Entity(tableName = "modules")
data class ModuleEntity(
    @PrimaryKey val id: String,
    val categoryId: String,
    val titleEn: String,
    val titleTa: String,
    val descriptionEn: String,
    val descriptionTa: String,
    val icon: String
)
```

#### 15. `UserProgressEntity` (`user_progress`)
```kotlin
@Entity(tableName = "user_progress")
data class UserProgressEntity(
    @PrimaryKey val id: String, // "$userId-$lessonId"
    val userId: String,
    val lessonId: String,
    val completedAt: Long
)
```

#### 16. `LearningAnalyticsEntity` (`learning_analytics`)
```kotlin
@Entity(tableName = "learning_analytics")
data class LearningAnalyticsEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val scenarioId: String,
    val categoryId: String,
    val decisionPath: String, // Comma-separated choice IDs
    val totalTimeSeconds: Int,
    val retryCount: Int,
    val wasSuccessful: Boolean,
    val timestamp: Long
)
```

---

## 4. Seed Datasets & Static Asset Verification (Category 17)

All bundled static data assets in `app/src/main/assets/seed/` parsed on first launch:

| Asset Filename | Record Count | Description & Schema Summary |
| :--- | :--- | :--- |
| `categories.json` | **4 Law Categories** | `id`, `titleEn`/`Ta`, `descriptionEn`/`Ta`, `icon` (`rent-law`, `wage-law`, `consumer-protection-act`, `posh-act`). |
| `legal_facts.json` | **104 Legal Facts** | `id`, `categoryId`, `textEn`/`Ta`, `sourceEn`/`Ta` (Citing Acts, Sections, and statutory provisions). |
| `scenarios_rent.json` | **5 Scenarios** | 5 Rent & Tenancy scenarios (`rent_1` to `rent_5`) with full stage trees & summaries. |
| `scenarios_wage.json` | **5 Scenarios** | 5 Wage & Salary scenarios (`wage_unpaid_salary`, `wage_below_minimum`, etc.). |
| `scenarios_consumer.json` | **5 Scenarios** | 5 Consumer Protection scenarios (`consumer_warranty_denied`, etc.). |
| `scenarios_posh.json` | **5 Scenarios** | 5 POSH Act workplace safety scenarios (`posh_complaint_ignored`, etc.). |

---

## 5. Security & Access Assumptions

### Firestore Security Rules
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
      
      match /completed_scenarios/{scenarioId} {
        allow read, write: if request.auth != null && request.auth.uid == userId;
      }
      
      match /saved_summaries/{summaryId} {
        allow read, write: if request.auth != null && request.auth.uid == userId;
      }
    }
  }
}
```
