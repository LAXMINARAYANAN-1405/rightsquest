# RightsQuest Android Implementation Documentation

This directory contains comprehensive technical and functional specifications extracted directly from the **RightsQuest Android Mobile Application** source code and seed datasets. This documentation serves as the single source of truth for constructing the RightsQuest Web Application while respecting the functional requirements of the Web PRD.

---

## 📚 Document Index

1. **[01_SCREEN_INVENTORY.md](file:///c:/Users/laxmi/Documents/DOCS/PDD-Mobile/Docs/01_SCREEN_INVENTORY.md)**
   - Complete inventory of all 15 screens in the application.
   - Specifies purpose, entry/exit navigation, complete UI hierarchy, buttons, forms, dialogs, bottom sheets, loading states, empty states, error states, validations, and user interactions.

2. **[02_SCENARIO_ENGINE.md](file:///c:/Users/laxmi/Documents/DOCS/PDD-Mobile/Docs/02_SCENARIO_ENGINE.md)** *(Highest Priority)*
   - Detailed specification for all 4 legal categories (**Rent & Tenancy Law**, **Wage & Salary Law**, **Consumer Protection Law**, **POSH Act**).
   - Exhaustive coverage of all 20 scenario branching decision trees.
   - Stage-by-stage text, choice options, correct/incorrect path classification, success/failure conditions, retry mechanics, XP awards, summary generation, and database updates.
   - Complete Mermaid flow diagrams for **every single scenario** (20 diagrams).

3. **[03_FIRESTORE_DATA_MODELS.md](file:///c:/Users/laxmi/Documents/DOCS/PDD-Mobile/Docs/03_FIRESTORE_DATA_MODELS.md)**
   - Firestore schema definition (`users` collection and sub-collections).
   - Room local database entities and relational models (`ScenarioEntity`, `ScenarioStageEntity`, `ChoiceEntity`, `SummaryDataEntity`, `CompletedScenariosEntity`, `UserStatsEntity`, `AchievementEntity`, `SavedSummariesEntity`, `RecentActivityEntity`, `LearningAnalyticsEntity`).
   - Read/write patterns, offline sync assumptions, and security rules.

4. **[04_COMPONENT_LIBRARY.md](file:///c:/Users/laxmi/Documents/DOCS/PDD-Mobile/Docs/04_COMPONENT_LIBRARY.md)**
   - Reusable UI component breakdown (Cards, Buttons, Inputs, Progress Indicators, Dialogs, Badges, Bottom Navigation, Headers, Scenario Cards, Summary Cards, Statistics Cards, Celebration Layers).

5. **[05_NAVIGATION_GRAPH.md](file:///c:/Users/laxmi/Documents/DOCS/PDD-Mobile/Docs/05_NAVIGATION_GRAPH.md)**
   - Full navigation map, route endpoints, graph nesting structure, animation transitions, deep links, parameter passing, and backstack behavior rules.

6. **[06_ASSET_MANIFEST.md](file:///c:/Users/laxmi/Documents/DOCS/PDD-Mobile/Docs/06_ASSET_MANIFEST.md)**
   - Brand color palette (Primary Green `#22C55E`, Surface tokens, Light/Dark theme mappings).
   - Typography specifications (`RightsQuestTextStyles`).
   - Material Symbols icons and emoji assets.
   - Motion and transition specs (Durations, easings, spring animations, count-up numbers).

7. **[07_BUSINESS_LOGIC.md](file:///c:/Users/laxmi/Documents/DOCS/PDD-Mobile/Docs/07_BUSINESS_LOGIC.md)**
   - Gamification rules (XP awards: +100 for completion, +20 for bookmarking summaries).
   - Daily streak tracking and reset mechanisms.
   - Literacy score percentage calculation `(completedCount / 20) * 100`.
   - Dynamic Legal Rank thresholds (Legal Beginner, Rights Explorer, Legal Advocate, Justice Navigator).
   - Bilingual language engine (`LanguageEngine`) supporting English (`en`), Tamil (`ta`), and Bilingual (`both`).
   - Offline-first behavior and validation logic.

8. **[08_RESPONSIVE_SPECIFICATIONS.md](file:///c:/Users/laxmi/Documents/DOCS/PDD-Mobile/Docs/08_RESPONSIVE_SPECIFICATIONS.md)**
   - Screen-by-screen breakdown describing what remains identical on web vs. what adapts for Tablet/Desktop viewport widths (max-width containers, drawer navigation, multi-column grid layouts, split-screen scenario players).

---

## 🎯 Architecture Summary

- **Mobile Tech Stack:** Kotlin, Jetpack Compose, Material Design 3, MVVM + Clean Architecture, Room Database, Hilt DI, Firebase Auth & Firestore.
- **Language Support:** English, Tamil, and Dual-Language (Stacked vertically with distinct typography styles).
- **Gamification Unit Values:**
  - Scenario Completion: **+100 XP**
  - Summary Bookmarking: **+20 XP**
  - Total Scenarios in Library: **20 Scenarios** across 4 Categories.
