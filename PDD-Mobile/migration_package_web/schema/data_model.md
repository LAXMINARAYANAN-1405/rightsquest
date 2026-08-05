# Data Model Comparison & Web Consumption Guide

This document explains how data is structured and stored in the Android application compared to how it should be consumed in the RightsQuest Web application.

---

## 1. Android Architecture (Room SQLite Relational Model)

In the Android application, seed JSON files are read during database creation by `ScenarioSeedParser.kt` and normalized into relational SQLite tables managed by Android Room ORM.

### Android Entity ER Diagram
```
LawCategoryEntity (id)
    │
    ├───> ScenarioEntity (id, categoryId)
    │        │
    │        ├───> ScenarioStageEntity (stageId, scenarioId, localStageId)
    │        │         │
    │        │         └───> ChoiceEntity (choiceId, stageId, localChoiceId)
    │        │
    │        └───> SummaryDataEntity (scenarioId)
    │
    └───> LegalFactEntity (id, categoryId)
```

### Android Key Formats
* **`stageId`**: Formatted as `${scenarioId}-${localStageId}` (e.g. `rent_1-start`, `rent_1-outcome_success`).
* **`choiceId`**: Formatted as `${stageId}-${localChoiceId}` (e.g. `rent_1-start-c1`).
* **Storage**: String arrays (`actionsEn`, `documentsEn`) are converted to JSON strings using Room `@TypeConverter`.

---

## 2. Recommended Web Architecture (Nested JSON & Firestore)

Unlike Android, the Web application does **not** need a relational SQLite database. Modern web frameworks (Next.js / React) can consume the data in two optimal ways:

### Approach A: Direct In-Memory JSON (Recommended for Client Engine)
Import the JSON datasets directly into TypeScript state / memory using `RightsQuestContentLoader`.
* **Advantage:** Zero database query latency, fast client-side state machine evaluation, works 100% offline via PWA caching.
* **Data Structure:** Keep the nested tree structure exactly as provided in `data/scenarios_*.json`.

```
ScenarioFull
  ├── scenario: ScenarioMeta { id, categoryId, titleEn, titleTa }
  ├── stages: Stage[] [
  │     { localStageId, type, titleEn, titleTa, textEn, textTa, outcomeType, choices: Choice[] }
  │   ]
  └── summary: ScenarioSummary { scenarioId, situationEn, meaningEn, actionsEn, documentsEn... }
```

---

### Approach B: Cloud Firestore Database (For Cloud Sync & Backend)

For syncing user completions, bookmarking, and cloud profiles, Web should use Google Cloud Firestore matching the existing Android Firestore collections.

#### Collection Layout
```
/users/{userId}
   ├── totalXP: number
   ├── currentStreak: number
   ├── lastActiveDate: timestamp
   │
   ├── /completed_scenarios/{scenarioId}
   │     ├── scenarioId: string
   │     ├── categoryId: string
   │     ├── completedAt: timestamp
   │     ├── exploredChoicesCount: number
   │     └── retryCount: number
   │
   └── /saved_summaries/{summaryId}
         ├── id: string
         ├── scenarioId: string
         ├── date: string (ISO8601)
         └── status: "SUCCESS"
```

---

## 3. Data Transformation & Field Mapping Summary

| Field Type | Android Room Representation | Web (JSON / Firestore) Representation |
| :--- | :--- | :--- |
| **Categories** | Table `law_categories` | Array in `categories.json` or `/categories` collection |
| **Scenarios** | Table `scenarios` | Nested object in `scenarios_*.json` |
| **Stages** | Table `scenario_stages` (FK to scenario) | Array property `stages` inside scenario object |
| **Choices** | Table `choices` (FK to stage) | Nested array property `choices` inside stage object |
| **Summary** | Table `summary_data` (FK to scenario) | Property `summary` inside scenario object |
| **String Lists**| Room `@TypeConverter` JSON string | Native TypeScript string array (`string[]`) |
