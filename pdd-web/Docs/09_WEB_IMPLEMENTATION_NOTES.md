# Web Implementation Guide & Architecture Specifications

This document bridges the **RightsQuest Android Mobile Application** Kotlin/Jetpack Compose implementation with the **RightsQuest Next.js/React Web Application**. It eliminates implementation ambiguity for web development by detailing screen-by-screen requirements, responsive breakpoint adaptations, component reuse strategies, navigation mapping, and Firebase integrations.

---

## Table of Contents
1. [Global Architecture & Web Conventions](#1-global-architecture--web-conventions)
2. [Screen 1: Splash Screen (`/splash` / `/`)](#1-splash-screen-splash--)
3. [Screen 2: Language Selection Screen (`/onboarding/language`)](#2-language-selection-screen-onboardinglanguage)
4. [Screen 3: Goals Selection Screen (`/onboarding/goals`)](#3-goals-selection-screen-onboardinggoals)
5. [Screen 4: Welcome Screen (`/welcome`)](#4-welcome-screen-welcome)
6. [Screen 5: Login Screen (`/login`)](#5-login-screen-login)
7. [Screen 6: Register Screen (`/register`)](#6-register-screen-register)
8. [Screen 7: Forgot Password Screen (`/forgot-password`)](#7-forgot-password-screen-forgot-password)
9. [Screen 8: Profile Setup Screen (`/profile-setup`)](#8-profile-setup-screen-profile-setup)
10. [Screen 9: Home Dashboard Screen (`/dashboard` / `/`)](#9-home-dashboard-screen-dashboard--)
11. [Screen 10: Module List (Learn) Screen (`/learn`)](#10-module-list-learn-screen-learn)
12. [Screen 11: Law Detail Screen (`/learn/[moduleId]`)](#11-law-detail-screen-learnmoduleid)
13. [Screen 12: Scenario Player Screen (`/scenario/[scenarioId]`)](#12-scenario-player-screen-scenarioscenarioid)
14. [Screen 13: Library Screen (`/library`)](#13-library-screen-library)
15. [Screen 14: Progress Screen (`/progress`)](#14-progress-screen-progress)
16. [Screen 15: Settings Screen (`/settings`)](#15-settings-screen-settings)

---

## 1. Global Architecture & Web Conventions

### Tech Stack & Framework Assumptions
- **Framework:** Next.js (App Router) with TypeScript (`.tsx`).
- **Styling:** Vanilla CSS / CSS Modules with core design system tokens in `globals.css`.
- **Backend / DB:** Firebase Authentication (`firebase/auth`) & Cloud Firestore (`firebase/firestore`).
- **State Management:** React Context API (`AuthContext`, `PreferencesContext`) + Custom Hooks (`useAuth`, `useProgress`, `useScenario`).

### Responsive Viewport Breakpoints
- **Mobile (`sm`):** `< 640px` — Matches 1:1 single-column Android layout. Bottom navigation bar visible.
- **Tablet (`md`):** `640px – 1024px` — 2-column grid adaptation, centered container limits (max-width `650px` or `768px`). Side navigation drawer optional.
- **Desktop (`lg` / `xl`):** `> 1024px` — Sidebar fixed navigation (replaces bottom bar), split-screen scenario player (Context left, Options right), multi-column analytics grid. Maximum container width bounded to `1200px` to maintain readability.

---

## Screen Specifications

### 1. Splash Screen (`/splash` / `/`)

* **Screen Purpose:** Initial entry gate that inspects session state (Auth status, onboarding completion) while displaying brand identity.
* **Android Implementation Summary:** Jetpack Compose `SplashScreen.kt` with scale animation, 3 pulsing dots (`LoadingDots`), 800ms delay before async check, 2000ms auto-navigation.
* **Required Web Implementation:** Lightweight client wrapper or middleware redirect checking `localStorage` (for onboarding) and `onAuthStateChanged` (for Firebase session).
* **Desktop Layout Adaptation:** Centered hero card (`400px` max width) inside full-viewport vertical gradient overlay.
* **Tablet Layout Adaptation:** Identical centered hero element.
* **Mobile Layout Adaptation:** 100vh full-bleed centered flexbox container.
* **Components to Reuse:** Brand logo SVG/Icon (`RightsQuestLogo`), `LoadingDots` pulse animation.
* **Components to Create:** `ClientSplashGuard.tsx`.
* **Behaviour That Must Remain Identical:** Auto-advance after auth check completes; fallback to `/welcome` or `/onboarding/language` if unauthenticated.
* **Navigation Behaviour:** Replaces current history stack (`router.replace()`).
* **Firebase Interactions:** Reads `firebaseAuth.currentUser` status.
* **Responsive Considerations:** Prevent page layout shift by setting root body background to navy `#0D1B2A`.

---

### 2. Language Selection Screen (`/onboarding/language`)

* **Screen Purpose:** First-time onboarding step allowing users to select language mode (`en`, `ta`, `both`).
* **Android Implementation Summary:** `LanguageSelectionScreen.kt` featuring step indicator (Step 1/2), radio cards, and primary solid Continue CTA.
* **Required Web Implementation:** Client component managing language state, persisting choice to `UserPreferencesStore` (`localStorage` + Firestore if auth).
* **Desktop Layout Adaptation:** Centered modal container (`540px` max width) with subtle glassmorphic backdrop.
* **Tablet Layout Adaptation:** Centered container (`500px` max width).
* **Mobile Layout Adaptation:** Full-width padded form layout (`24dp` padding).
* **Components to Reuse:** `LanguageOptionCard`, `RQButton`, `OnboardingStepIndicator`.
* **Components to Create:** `LanguageSelectionForm.tsx`.
* **Behaviour That Must Remain Identical:** Defaults to `"both"` mode; tap updates active selection with visual highlight border.
* **Navigation Behaviour:** `router.push('/onboarding/goals')`.
* **Firebase Interactions:** If user logged in, writes `preferredLanguage` to `/users/{uid}` document.
* **Responsive Considerations:** Card touch targets must remain $\ge 48\text{px}$ height across all viewports.

---

### 3. Goals Selection Screen (`/onboarding/goals`)

* **Screen Purpose:** Second onboarding step capturing legal interest categories to customize recommendations.
* **Android Implementation Summary:** `GoalsSelectionScreen.kt` with multi-select toggleable goal chips and disabled primary CTA when zero selected.
* **Required Web Implementation:** Interactive multi-select grid with state validation.
* **Desktop Layout Adaptation:** 2x2 grid of goal option cards (`600px` container width).
* **Tablet Layout Adaptation:** 2x2 grid of goal option cards.
* **Mobile Layout Adaptation:** Vertical stacked list of goal cards.
* **Components to Reuse:** `GoalCard`, `RQButton`, `OnboardingStepIndicator`.
* **Components to Create:** `GoalsSelectionGrid.tsx`.
* **Behaviour That Must Remain Identical:** Primary button disabled when 0 items selected; Toast alert if submitted without selection.
* **Navigation Behaviour:** Tapping "Get Started" navigates to `/welcome` or `/dashboard`.
* **Firebase Interactions:** Writes selected goals to user profile if authenticated.
* **Responsive Considerations:** Active selection states use Primary Green border `#22C55E` and 15% opacity background fill.

---

### 4. Welcome Screen (`/welcome`)

* **Screen Purpose:** Public entry choice screen offering Sign In, Create Account, or Guest Mode.
* **Android Implementation Summary:** `WelcomeScreen.kt` displaying app logo, headline text, solid Create Account button, outlined Sign In button, and guest text button.
* **Required Web Implementation:** Landing page view with clean CTA hierarchy.
* **Desktop Layout Adaptation:** 2-column hero split: Left column features brand graphic and value proposition; Right column features auth action cards.
* **Tablet Layout Adaptation:** Centered vertical stack (`500px` container).
* **Mobile Layout Adaptation:** Bottom-aligned CTA action stack.
* **Components to Reuse:** `RightsQuestLogo`, `RQButton`, `RQSecondaryButton`.
* **Components to Create:** `WelcomeLandingHero.tsx`.
* **Behaviour That Must Remain Identical:** Guest mode grants instant access without credentials; Auth options navigate to login/register.
* **Navigation Behaviour:** Direct routing to `/login`, `/register`, or `/dashboard` (Guest).
* **Firebase Interactions:** Guest mode does not trigger Firebase Auth.
* **Responsive Considerations:** Full viewport height without vertical scrollbar on standard desktop displays.

---

### 5. Login Screen (`/login`)

* **Screen Purpose:** Authenticates existing users via Email/Password or Google Sign-In.
* **Android Implementation Summary:** `LoginScreen.kt` with `RQTextField` email/password inputs, password visibility toggle, loading spinner on submit, Google login button.
* **Required Web Implementation:** Client authentication form with Firebase SDK integration.
* **Desktop Layout Adaptation:** Centered glassmorphic card container (`450px` width) on dark navy gradient surface.
* **Tablet Layout Adaptation:** Centered card container (`450px` width).
* **Mobile Layout Adaptation:** Full width form container with top logo header.
* **Components to Reuse:** `RQTextField`, `RQButton`, `RQOutlinedButton` (Google), `AuthHeader`, `AuthDivider`.
* **Components to Create:** `LoginForm.tsx`.
* **Behaviour That Must Remain Identical:** Validate email format and non-empty password before submitting; disable inputs and show spinner during request.
* **Navigation Behaviour:** `router.replace('/dashboard')` on success.
* **Firebase Interactions:** Calls `signInWithEmailAndPassword()` or `signInWithPopup(googleProvider)`.
* **Responsive Considerations:** Ensure form fields support auto-complete and keyboard navigation (Tab / Enter).

---

### 6. Register Screen (`/register`)

* **Screen Purpose:** Registers new user accounts with Full Name, Email, Password, and Password Confirmation.
* **Android Implementation Summary:** `RegisterScreen.kt` with form validation (name non-empty, email format, password length $\ge 6$, password confirmation match).
* **Required Web Implementation:** Web registration form with inline error alerts.
* **Desktop Layout Adaptation:** Centered form card (`450px` width).
* **Tablet Layout Adaptation:** Centered form card (`450px` width).
* **Mobile Layout Adaptation:** Full width form container.
* **Components to Reuse:** `RQTextField`, `RQButton`, `RQOutlinedButton`.
* **Components to Create:** `RegisterForm.tsx`.
* **Behaviour That Must Remain Identical:** Password mismatch inline error; minimum 6-character length enforcement.
* **Navigation Behaviour:** `router.push('/profile-setup')` on registration success.
* **Firebase Interactions:** Calls `createUserWithEmailAndPassword()` and `updateProfile({ displayName: name })`.
* **Responsive Considerations:** Provide accessible aria-invalid tags for invalid input fields.

---

### 7. Forgot Password Screen (`/forgot-password`)

* **Screen Purpose:** Dispatches password reset emails via Firebase Authentication.
* **Android Implementation Summary:** `ForgotPasswordScreen.kt` with single email input and confirmation banner.
* **Required Web Implementation:** Password recovery form with success state view.
* **Desktop Layout Adaptation:** Centered card container (`450px` width).
* **Tablet Layout Adaptation:** Centered card container (`450px` width).
* **Mobile Layout Adaptation:** Padded single column view with top back arrow.
* **Components to Reuse:** `RQTextField`, `RQButton`, `RQIconButton`.
* **Components to Create:** `ForgotPasswordForm.tsx`.
* **Behaviour That Must Remain Identical:** Display success alert banner upon successful dispatch; return to login button.
* **Navigation Behaviour:** Back button returns to `/login`.
* **Firebase Interactions:** Calls `sendPasswordResetEmail(auth, email)`.
* **Responsive Considerations:** Clear user messaging if email format is invalid.

---

### 8. Profile Setup Screen (`/profile-setup`)

* **Screen Purpose:** Post-registration setup for language preferences and topic interests.
* **Android Implementation Summary:** `ProfileSetupScreen.kt` combining language option chips and topic chips.
* **Required Web Implementation:** Guided step form updating user profile in Firestore.
* **Desktop Layout Adaptation:** Centered setup container (`600px` max width).
* **Tablet Layout Adaptation:** Centered container (`550px` width).
* **Mobile Layout Adaptation:** Vertical scrollable form view.
* **Components to Reuse:** `LanguageOptionCard`, `GoalCard`, `RQButton`.
* **Components to Create:** `ProfileSetupWizard.tsx`.
* **Behaviour That Must Remain Identical:** Default language `"en"`; pre-populates default settings.
* **Navigation Behaviour:** `router.replace('/dashboard')` upon completion.
* **Firebase Interactions:** Writes initial user profile document to `/users/{uid}` in Firestore.
* **Responsive Considerations:** Ensure setup progress is saved locally in case of network interruption.

---

### 9. Home Dashboard Screen (`/dashboard` / `/`)

* **Screen Purpose:** Main user hub showing streak counter, total XP, rank badge, recommended scenario CTA, 4 law categories, daily legal fact, and recent activity.
* **Android Implementation Summary:** `HomeScreen.kt` with LazyColumn max width `650px`, dashboard stat grid, progress bar, category cards, daily tip box, recent activity list.
* **Required Web Implementation:** Main dashboard dashboard page with real-time Firestore/local state hooks.
* **Desktop Layout Adaptation:** 2-Column Dashboard Layout: Left column (`700px`) contains Stats Header, Recommended Scenario Card, and Recent Activity; Right Column (`400px`) contains Law Category Grid & Daily Legal Fact Card.
* **Tablet Layout Adaptation:** Single column layout (`650px` max width centered).
* **Mobile Layout Adaptation:** Single column vertical scroll layout with bottom navigation bar.
* **Components to Reuse:** `RQCard`, `RQStatCard`, `RQLinearProgressIndicator`, `RQButton`, `RQEmptyState`.
* **Components to Create:** `DashboardHeader.tsx`, `RecommendedScenarioWidget.tsx`, `CategoryGrid.tsx`, `DailyFactCard.tsx`.
* **Behaviour That Must Remain Identical:** Displays streak and XP in real-time; clicking recommended scenario launches scenario player immediately.
* **Navigation Behaviour:** Category clicks navigate to `/learn/[moduleId]`; Scenario clicks navigate to `/scenario/[scenarioId]`.
* **Firebase Interactions:** Subscribes to `/users/{uid}` document snapshot for XP/streak updates.
* **Responsive Considerations:** On desktop, replace mobile bottom bar with a sticky left desktop sidebar (`NavigationSidebar.tsx`).

---

### 10. Module List (Learn) Screen (`/learn`)

* **Screen Purpose:** Browse all 4 legal categories, search modules, and filter by difficulty/completion status.
* **Android Implementation Summary:** `ModuleListScreen.kt` with search text input, filter chips (All, Beginner, Intermediate, Advanced, Completed), and 4 category module cards.
* **Required Web Implementation:** Module catalog page with instantaneous client-side search filtering.
* **Desktop Layout Adaptation:** 2x2 grid of category module cards with top search & filter toolbar.
* **Tablet Layout Adaptation:** 2x2 grid of category module cards.
* **Mobile Layout Adaptation:** Single column list of category cards.
* **Components to Reuse:** `RQCard`, `RQTextField`, `RQEmptyState`, `FilterChip`.
* **Components to Create:** `ModuleSearchHeader.tsx`, `ModuleCategoryCard.tsx`.
* **Behaviour That Must Remain Identical:** Shows zero-results `RQEmptyState` when search query yields no matches.
* **Navigation Behaviour:** Clicking module card navigates to `/learn/[moduleId]`.
* **Firebase Interactions:** Reads category completion progress from user completed scenarios state.
* **Responsive Considerations:** Search input must include clear button (`X`) and debounce filter updates for smooth rendering.

---

### 11. Law Detail Screen (`/learn/[moduleId]`)

* **Screen Purpose:** Category overview page displaying legal articles, key provisions, and 5 category scenarios with lock/unlock status.
* **Android Implementation Summary:** `LawDetailScreen.kt` with hero header, expandable legal facts accordion, and scenarios list.
* **Required Web Implementation:** Detailed category view with interactive accordion and scenario list.
* **Desktop Layout Adaptation:** Split view: Left column (`450px`) displays Category Overview, Legal Provisions Accordion, and Progress; Right column (`650px`) displays the 5 Scenario Item Cards.
* **Tablet Layout Adaptation:** Vertical stack layout (`650px` max width).
* **Mobile Layout Adaptation:** Single column vertical scroll view with top app bar back button.
* **Components to Reuse:** `RQCard`, `RQButton`, `RQLinearProgressIndicator`, `ScenarioItemCard`.
* **Components to Create:** `LawHeroBanner.tsx`, `LegalProvisionsAccordion.tsx`, `ScenarioList.tsx`.
* **Behaviour That Must Remain Identical:** Displays checkmark for completed scenarios; sequential unlock indicator.
* **Navigation Behaviour:** Back button returns to `/learn` or `/dashboard`; Scenario click launches `/scenario/[scenarioId]`.
* **Firebase Interactions:** Queries completed scenario records for active user.
* **Responsive Considerations:** Expandable accordion panels must feature smooth CSS height transition (`duration-200`).

---

### 12. Scenario Player Screen (`/scenario/[scenarioId]`)

* **Screen Purpose:** Interactive branching decision engine executing scenarios, choice evaluations, outcomes, summaries, bookmarking, and celebrations.
* **Android Implementation Summary:** `ScenarioPlayerScreen.kt` executing state machine (`ContextStage`, `OutcomeStage`, `SummaryStage`, `CompletedStage`). Vertical slide-up modal transition.
* **Required Web Implementation:** Full-screen modal overlay or dedicated scenario player container running decision tree state machine.
* **Desktop Layout Adaptation:** 2-Column Split-Screen Scenario Player: Left Column (`500px`) contains Scenario Narrative / Situation context; Right Column (`600px`) contains Choice Cards, Outcome Banners, or Summary checklist. Sticky bottom CTA bar spans container width.
* **Tablet Layout Adaptation:** Centered single-column container (`650px` max width).
* **Mobile Layout Adaptation:** Full-bleed single column container with top progress header bar.
* **Components to Reuse:** `ScenarioHeader`, `ChoiceCard`, `OutcomeBanner`, `SummaryCard`, `CelebrationLayer`, `RQButton`.
* **Components to Create:** `ScenarioEnginePlayer.tsx`, `ContextStageView.tsx`, `OutcomeStageView.tsx`, `SummaryStageView.tsx`, `CompletedStageView.tsx`.
* **Behaviour That Must Remain Identical:**
  - Choices locked until explicitly selected;
  - `LOSS`/`WARNING` triggers retry loop (`retryCount + 1`) disabling previous wrong choices;
  - `SUCCESS` unlocks +100 XP award, confetti animation (`CelebrationLayer`), summary bookmarking (+20 XP), and rank increase alert.
* **Navigation Behaviour:** Close (`X`) prompts exit dialog; Completion CTAs route to next scenario or `/learn/[moduleId]`.
* **Firebase Interactions:** Writes completed scenario document to `/users/{uid}/completed_scenarios/{scenarioId}` and updates `totalXP`/`currentStreak` in `/users/{uid}`.
* **Responsive Considerations:** Confetti particle overlay must render on full screen canvas without blocking user click events (`pointer-events: none`).

---

### 13. Library Screen (`/library`)

* **Screen Purpose:** Offline reference repository of legal terms, 104 legal facts, and user's saved scenario summaries.
* **Android Implementation Summary:** `LibraryScreen.kt` with Tab Row ("Articles & Terms" vs "Saved Summaries"), search bar, category pills, expandable fact cards, and saved summary cards with deletion.
* **Required Web Implementation:** Reference library hub with client tab toggling and instant text filter.
* **Desktop Layout Adaptation:** Top Search & Filter Bar, 2-Column Grid for Legal Fact Cards or Saved Summary Cards (`1100px` max width).
* **Tablet Layout Adaptation:** Single column grid (`650px` max width).
* **Mobile Layout Adaptation:** Single column list view with tab switcher.
* **Components to Reuse:** `RQCard`, `RQTextField`, `RQEmptyState`, `SavedSummaryCard`, `LegalFactCard`.
* **Components to Create:** `LibraryTabSwitch.tsx`, `LegalFactsList.tsx`, `SavedSummariesList.tsx`.
* **Behaviour That Must Remain Identical:** Searching filters both legal facts and saved summaries by keyword; Deleting summary shows confirmation alert and removes record.
* **Navigation Behaviour:** Remembers active tab state during session.
* **Firebase Interactions:** Reads `/users/{uid}/saved_summaries` collection.
* **Responsive Considerations:** Expanded legal facts show source citations (`sourceEn` / `sourceTa`) in muted typography style.

---

### 14. Progress Screen (`/progress`)

* **Screen Purpose:** User analytics dashboard showing Legal Literacy Score %, Total XP, Current Streak, 4 Category Progress Bars, and 11 Achievement Badges.
* **Android Implementation Summary:** `ProgressScreen.kt` with stats grid, literacy progress bar, category breakdown bars, and 11 achievement badge cards (locked badges rendered at 40% opacity).
* **Required Web Implementation:** Analytics page with dynamic score computing and badge detail modal.
* **Desktop Layout Adaptation:** 2-Column Analytics Layout: Left Column (`500px`) contains Literacy Score Card, Level Rank Badge, and Category Progress Bars; Right Column (`600px`) contains Key Stats Grid and 11 Achievement Badges Grid.
* **Tablet Layout Adaptation:** Single column layout (`650px` max width).
* **Mobile Layout Adaptation:** Single column layout with bottom nav.
* **Components to Reuse:** `RQCard`, `RQStatCard`, `RQLinearProgressIndicator`, `AchievementBadgeCard`.
* **Components to Create:** `LiteracyRankCard.tsx`, `CategoryProgressList.tsx`, `AchievementsGrid.tsx`, `BadgeDetailModal.tsx`.
* **Behaviour That Must Remain Identical:** Locked badges displayed with 40% opacity; Tapping badge opens detail modal with unlock criteria and timestamp.
* **Navigation Behaviour:** Internal modal opens for badge inspection.
* **Firebase Interactions:** Reads `/users/{uid}` metadata and completed scenarios list.
* **Responsive Considerations:** Achievement grid renders 4 columns on desktop, 3 columns on tablet, 2 columns on mobile.

---

### 15. Settings Screen (`/settings`)

* **Screen Purpose:** Account management, language selection, dark mode toggles, notification reminders, offline data refresh, sign out, and progress reset.
* **Android Implementation Summary:** `SettingsScreen.kt` with profile header, segmented language buttons, theme switch, destructive sign out and reset progress action buttons with confirmation dialogs.
* **Required Web Implementation:** Settings configuration panel with instant preference persistence.
* **Desktop Layout Adaptation:** Centered settings panel (`650px` max width) with grouped visual card sections.
* **Tablet Layout Adaptation:** Centered panel (`650px` width).
* **Mobile Layout Adaptation:** Padded list layout.
* **Components to Reuse:** `RQCard`, `RQButton`, `SettingsItemRow`, `ConfirmationDialog`.
* **Components to Create:** `SettingsPanel.tsx`, `LanguagePreferenceSelector.tsx`, `ThemeToggleRow.tsx`.
* **Behaviour That Must Remain Identical:** Sign out prompts confirmation dialog; Reset progress prompts danger warning modal before clearing user data.
* **Navigation Behaviour:** Sign out redirects to `/welcome` clearing session history.
* **Firebase Interactions:** Calls `signOut(auth)` on logout; deletes Firestore sub-collections on user reset.
* **Responsive Considerations:** Theme toggle applies `.dark` class to root HTML element immediately without page reload.
