# Firestore & Database Specifications

This document documents the database models, collections, documents, fields, local storage entities, read/write patterns, and security rules for the RightsQuest application.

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

## 2. Cloud Synchronization Sub-Collections (Web Backend Mapping)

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

## 3. Local Room Database Entities (`RightsQuestDatabase`)

Room serves as the offline-first caching layer. All seed scenarios, legal facts, user stats, and activity feeds are stored locally in Room.

```mermaid
erDiagram
    UserStatsEntity ||--o{ CompletedScenariosEntity : tracks
    UserStatsEntity ||--o{ SavedSummariesEntity : bookmarks
    UserStatsEntity ||--o{ AchievementEntity : unlocks
    ScenarioEntity ||--|{ ScenarioStageEntity : contains
    ScenarioStageEntity ||--|{ ChoiceEntity : branches
    ScenarioEntity ||--|| SummaryDataEntity : includes
```

### Entity Schemas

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
    primaryKeys = ["userId", "badgeId"]
)
data class AchievementEntity(
    val userId: String,
    val badgeId: String,
    val titleEn: String,
    val titleTa: String,
    val descriptionEn: String,
    val descriptionTa: String,
    val currentProgress: Int,
    val maxProgress: Int,
    val isUnlocked: Boolean,
    val unlockedAt: Long?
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

---

## 4. Database Read & Write Operations

### Authentication & Profile Fetch/Creation
* **Trigger:** User Sign-In or Registration.
* **Operation:** Reads `/users/{uid}` in Firestore. If document exists, fetches fields and updates `lastActiveDate`. If document does not exist, creates document with `totalXP = 0` and `currentStreak = 0`. If offline, falls back to local cache or temporary offline profile.

### Scenario Completion Execution
* **Trigger:** User reaches `SUCCESS` outcome stage and completes scenario.
* **Operations:**
  1. Inserts record into Room `completed_scenarios` table.
  2. Executes `addXp(userId, 100)` on Room `user_stats`.
  3. Computes daily streak (checks if last active date was yesterday; increments streak or sets to 1).
  4. Inserts two activity logs into `recent_activities` ("Completed scenario" and "+100 XP").
  5. Evaluates badge criteria and unlocks corresponding achievements in `achievements`.
  6. Asynchronously updates Firestore document `/users/{uid}` with new `totalXP`, `currentStreak`, and `lastActiveDate`.

### Summary Bookmarking
* **Trigger:** User taps "Bookmark Summary" on Summary Stage.
* **Operations:**
  1. Inserts record into Room `saved_summaries`.
  2. Executes `addXp(userId, 20)` on Room `user_stats`.
  3. Inserts activity log "+20 XP for bookmarking summary".
  4. Increments "summary_keeper" badge progress.
  5. Syncs updated `totalXP` to Firestore `/users/{uid}`.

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

### Security Principles
1. **Authenticated Access:** Unauthenticated guest users operate strictly in local memory and Room cache. Firestore sync occurs only when authenticated with Firebase Auth.
2. **User Data Isolation:** Users can only read and write their own profile and progress sub-collections.
3. **Data Integrity:** XP and streak updates are validated against client-side cap calculations to prevent arbitrary score manipulation on web API calls.
