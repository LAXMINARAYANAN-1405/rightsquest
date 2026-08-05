# RightsQuest Specification & Implementation Documentation

This directory contains the comprehensive technical and functional specifications extracted directly from the **RightsQuest Android Mobile Application** source code, Room database entities, Jetpack Compose layouts, business logic managers, and seed JSON datasets. This documentation serves as the **primary implementation reference** for building the RightsQuest Web Application.

---

## 📚 Document Index

1. **[01_SCREEN_INVENTORY.md](file:///c:/Users/laxmi/Documents/DOCS/pdd-web/Docs/01_SCREEN_INVENTORY.md)**
   - Complete inventory of all 15 screens in the application.
   - Specifies purpose, entry/exit navigation, complete UI hierarchy, buttons, forms, dialogs, bottom sheets, loading states, empty states, error states, validations, and user interactions.

2. **[02_SCENARIO_ENGINE.md](file:///c:/Users/laxmi/Documents/DOCS/pdd-web/Docs/02_SCENARIO_ENGINE.md)** *(Highest Priority)*
   - Detailed specification for all 4 legal categories (**Rent & Tenancy Law**, **Wage & Salary Law**, **Consumer Protection Law**, **POSH Act**).
   - Exhaustive coverage of all 20 scenario branching decision trees.
   - Stage-by-stage text, choice options, correct/incorrect path classification, success/failure conditions, retry mechanics, XP awards, summary generation, and database updates.
   - Complete Mermaid flow diagrams for **every single scenario** (20 diagrams).

3. **[03_FIRESTORE_DATA_MODELS.md](file:///c:/Users/laxmi/Documents/DOCS/pdd-web/Docs/03_FIRESTORE_DATA_MODELS.md)**
   - Cloud Firestore schema definition (`users` collection and sub-collections `/completed_scenarios` & `/saved_summaries`).
   - Complete schema for all **16 local Room database entities** (`UserStatsEntity`, `CompletedScenariosEntity`, `SavedSummariesEntity`, `ScenarioEntity`, `ScenarioStageEntity`, `ChoiceEntity`, `SummaryDataEntity`, `AchievementEntity`, `RecentActivityEntity`, `LawCategoryEntity`, `LegalFactEntity`, `LessonEntity`, `LibraryArticleEntity`, `ModuleEntity`, `UserProgressEntity`, `LearningAnalyticsEntity`).
   - Read/write patterns, offline sync assumptions, seed asset inventory, and security rules.

4. **[04_COMPONENT_LIBRARY.md](file:///c:/Users/laxmi/Documents/DOCS/pdd-web/Docs/04_COMPONENT_LIBRARY.md)**
   - Reusable UI component breakdown (Base Background Gradient, Logo, Buttons System, Glassmorphic Cards, Progress Indicators, Scenario Components, Celebration Layer, Bottom Navigation, Empty States, Loading Dots, Form Inputs).

5. **[05_NAVIGATION_GRAPH.md](file:///c:/Users/laxmi/Documents/DOCS/pdd-web/Docs/05_NAVIGATION_GRAPH.md)**
   - Full navigation map (18 routes), graph nesting structure, animation transitions, deep links, argument contracts, and backstack behavior rules.

6. **[06_ASSET_MANIFEST.md](file:///c:/Users/laxmi/Documents/DOCS/pdd-web/Docs/06_ASSET_MANIFEST.md)**
   - Brand color palette (Primary Green `#22C55E`, Surface tokens, Light/Dark theme mappings).
   - Typography specifications (`RightsQuestTextStyles`).
   - Material Symbols icons and emoji assets.
   - Motion and transition specs (Durations, easings, spring animations, count-up numbers).

7. **[07_BUSINESS_LOGIC.md](file:///c:/Users/laxmi/Documents/DOCS/pdd-web/Docs/07_BUSINESS_LOGIC.md)**
   - Gamification rules (XP awards: +100 for completion, +20 for bookmarking summaries).
   - Daily streak tracking and reset mechanisms.
   - Literacy score percentage calculation `(completedCount / 20) * 100`.
   - **6 XP Legal Rank Tiers** (`Beginner`, `Aware Citizen`, `Rights Explorer`, `Legal Advocate`, `Rights Defender`, `Justice Guardian`).
   - **11 Achievement Badges Inventory & Matrix**.
   - Bilingual language engine (`LanguageEngine`) supporting English (`en`), Tamil (`ta`), and Bilingual (`both`).
   - Offline-first behavior and validation logic.

8. **[08_RESPONSIVE_SPECIFICATIONS.md](file:///c:/Users/laxmi/Documents/DOCS/pdd-web/Docs/08_RESPONSIVE_SPECIFICATIONS.md)**
   - Screen-by-screen breakdown describing what remains identical on web vs. what adapts for Tablet/Desktop viewport widths.

9. **[09_WEB_IMPLEMENTATION_NOTES.md](file:///c:/Users/laxmi/Documents/DOCS/pdd-web/Docs/09_WEB_IMPLEMENTATION_NOTES.md)** *(New Master Implementation Guide)*
   - Screen-by-screen bridge for Next.js/React web implementation across all 15 screens.
   - Covers: Purpose, Android implementation summary, Required web implementation, Desktop layout adaptation, Tablet layout adaptation, Mobile layout adaptation, Components to reuse, Components to create, Identical behaviors, Navigation, Firebase interactions, and Responsive considerations.

---

## 🎯 17-Point Specification Verification Matrix

| Category # | Verification Subject | Specification Location | Status |
| :--- | :--- | :--- | :--- |
| **1** | Every Screen (15/15) | `01_SCREEN_INVENTORY.md` & `09_WEB_IMPLEMENTATION_NOTES.md` | Verified |
| **2** | Every Navigation Flow | `05_NAVIGATION_GRAPH.md` & `09_WEB_IMPLEMENTATION_NOTES.md` | Verified |
| **3** | Every Reusable Component | `04_COMPONENT_LIBRARY.md` | Verified |
| **4** | Every Firestore Collection & Field | `03_FIRESTORE_DATA_MODELS.md` | Verified |
| **5** | Every Local Room Entity (16/16) | `03_FIRESTORE_DATA_MODELS.md` | Verified |
| **6** | Every Authentication Flow | `01_SCREEN_INVENTORY.md`, `07_BUSINESS_LOGIC.md`, `09_WEB_IMPLEMENTATION_NOTES.md` | Verified |
| **7** | Every Scenario (20/20) | `02_SCENARIO_ENGINE.md` | Verified |
| **8** | Every Scenario Stage | `02_SCENARIO_ENGINE.md` | Verified |
| **9** | Every Decision Branch | `02_SCENARIO_ENGINE.md` (20 Mermaid Diagrams) | Verified |
| **10** | Every XP Calculation | `07_BUSINESS_LOGIC.md` | Verified |
| **11** | Every Legal Rank (6 Tiers) | `07_BUSINESS_LOGIC.md` & `01_SCREEN_INVENTORY.md` | Verified |
| **12** | Every Achievement (11 Badges) | `07_BUSINESS_LOGIC.md` & `03_FIRESTORE_DATA_MODELS.md` | Verified |
| **13** | Every Streak Rule | `07_BUSINESS_LOGIC.md` | Verified |
| **14** | Every Bookmark Flow | `07_BUSINESS_LOGIC.md` & `01_SCREEN_INVENTORY.md` | Verified |
| **15** | Every Progress Update | `07_BUSINESS_LOGIC.md` & `03_FIRESTORE_DATA_MODELS.md` | Verified |
| **16** | Loading, Empty, & Error States | `01_SCREEN_INVENTORY.md` & `04_COMPONENT_LIBRARY.md` | Verified |
| **17** | Seed Data & Assets Verification | `03_FIRESTORE_DATA_MODELS.md` Section 4 & `07_BUSINESS_LOGIC.md` Section 8 | Verified |

---

## 🎯 Architecture Summary

- **Mobile Tech Stack:** Kotlin, Jetpack Compose, Material Design 3, MVVM + Clean Architecture, Room Database, Hilt DI, Firebase Auth & Firestore.
- **Web Tech Stack Target:** Next.js (App Router), TypeScript, Vanilla CSS, Firebase Authentication, Cloud Firestore.
- **Language Support:** English (`en`), Tamil (`ta`), and Dual-Language (`both` - Stacked vertically with distinct typography styles).
- **Gamification Unit Values:**
  - Scenario Completion: **+100 XP**
  - Summary Bookmarking: **+20 XP**
  - Total Curriculum Base: **20 Scenarios** across 4 Categories.
  - Total Legal Facts: **104 Legal Facts**.
