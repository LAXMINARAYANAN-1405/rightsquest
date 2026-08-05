# Reusable Component Library Specification

This document details all reusable UI components in the RightsQuest design system. Each component specification includes props/parameters, visual tokens, state variants, and exact behavior based on the Jetpack Compose composable definitions.

---

## Table of Contents
1. [Base Container & Background Components](#1-base-container--background-components)
2. [Buttons System](#2-buttons-system)
3. [Cards & Containers](#3-cards--containers)
4. [Progress & Statistical Indicators](#4-progress--statistical-indicators)
5. [Scenario & Learning Components](#5-scenario--learning-components)
6. [Navigation Components](#6-navigation-components)
7. [Dialogs, Alerts & Empty States](#7-dialogs-alerts--empty-states)
8. [Form Input Components](#8-form-input-components)

---

## 1. Base Container & Background Components

### `RightsQuestGradientBackground`
* **File:** `RightsQuestBackground.kt`
* **Purpose:** Provides the unified app-wide vertical navy-green gradient background with optional radial background glow.
* **Props:**
  * `showGlow: Boolean = true` — Renders a subtle radial gradient glow centered behind top hero content.
  * `modifier: Modifier`
* **Styling Tokens:**
  * Top Gradient Stop: `#0D1B2A` (Deep Navy) or `#0B0F0C` (Dark Mode Surface).
  * Mid Gradient Stop: `#1A3A5C` / `#0F1F14` (Mid Navy Green).
  * Radial Glow Color: `#22C55E` at 18% opacity.

### `RightsQuestLogo`
* **File:** `RightsQuestLogo.kt`
* **Purpose:** Renders the branded app logo icon (Rounded square with ⚖ scale emoji).
* **Props:**
  * `size: Dp = 110.dp` — Box dimensions.
  * `emojiSize: TextUnit = 52.sp` — Emoji font size.
* **Styling Tokens:**
  * Fill: Primary Green gradient (`#22C55E` $\rightarrow$ `#16A34A`).
  * Shape: `RoundedCornerShape(24.dp)`.

---

## 2. Buttons System

### `RQButton` (Primary CTA Button)
* **File:** `RightsQuestButtons.kt`
* **Purpose:** Main call-to-action button for screen submissions, scenario answer submissions, and onboarding progression.
* **Props:**
  * `text: String`
  * `onClick: () -> Unit`
  * `enabled: Boolean = true`
  * `isLoading: Boolean = false`
  * `modifier: Modifier`
* **States & Styling:**
  * Height: `54.dp`, Corner Radius: `14.dp`.
  * Background: `PrimaryGreen` (`#22C55E`).
  * Text Style: White, `SemiBold 16sp`.
  * Pressed State: Scale down to `0.97` scale (100ms tween).
  * Disabled State: `PrimaryGreen` at 30% opacity, text at 40% opacity.
  * Loading State: Hides text and renders centered `CircularProgressIndicator` (White, 24dp).

### `RQSecondaryButton` / `RQOutlinedButton`
* **File:** `RightsQuestButtons.kt`
* **Purpose:** Secondary action buttons (e.g. Sign In on Welcome, Google Sign-In).
* **Props:**
  * `text: String`
  * `onClick: () -> Unit`
  * `icon: ImageVector? = null`
  * `modifier: Modifier`
* **Styling Tokens:**
  * Background: Transparent.
  * Border: `1.5dp` solid, White at 35% opacity or `BorderLight`.
  * Height: `54.dp`, Corner Radius: `14.dp`.
  * Pressed Fill: White at 8% opacity overlay.

### `RQIconButton`
* **File:** `RightsQuestButtons.kt`
* **Purpose:** Icon actions (Back button, Close X button, Bookmark button).
* **Props:**
  * `icon: ImageVector`
  * `contentDescription: String?`
  * `onClick: () -> Unit`
  * `size: Dp = 44.dp` — Touch target diameter.
* **Styling Tokens:**
  * Background: White at 8% opacity, `RoundedCornerShape(12.dp)`.
  * Icon Tint: White or `PrimaryGreen`.

---

## 3. Cards & Containers

### `RQCard`
* **File:** `RQComponents.kt`
* **Purpose:** Universal glassmorphism card container for dashboard widgets, category rows, and form surfaces.
* **Props:**
  * `modifier: Modifier`
  * `onClick: (() -> Unit)? = null`
  * `content: @Composable ColumnScope.() -> Unit`
* **Styling Tokens:**
  * Background: White at 6% opacity (`CardSurface`).
  * Border: `1.dp`, White at 12% opacity (`CardBorder`).
  * Shape: `RoundedCornerShape(16.dp)`.
  * Ripple: Enabled if `onClick != null`.

### `RQStatCard`
* **File:** `RQComponents.kt`
* **Purpose:** Displays numerical dashboard metrics (Total XP, Streak, Completed Count).
* **Props:**
  * `title: String` — Metric title label (e.g. "Total XP").
  * `value: String` — Metric numerical value (e.g. "450 ⚡").
  * `subtitle: String?` — Secondary helper caption.
  * `icon: String` — Emoji or vector icon representation.
* **Layout:** Centered column inside `RQCard` with vibrant colored value typography.

---

## 4. Progress & Statistical Indicators

### `RQLinearProgressIndicator`
* **File:** `RQComponents.kt`
* **Purpose:** Animated horizontal progress bar for literacy score and scenario progress.
* **Props:**
  * `progress: Float` — Target progress value (`0.0f` to `1.0f`).
  * `height: Dp = 10.dp`
  * `modifier: Modifier`
* **Styling Tokens:**
  * Track Background: White at 12% opacity or `SurfaceLight`.
  * Indicator Bar: Gradient fill from `PrimaryGreen` (`#22C55E`) to `SecondaryGreen` (`#16A34A`).
  * Animation: Animated progress fill width with 600ms `EaseInOut` easing.
  * Shape: `CircleShape` (fully rounded caps).

### `OnboardingStepIndicator`
* **File:** `OnboardingStepIndicator.kt`
* **Purpose:** Shows step progression dot sequence during onboarding (Step 1 of 2, etc.).
* **Props:**
  * `totalSteps: Int`
  * `currentStep: Int`
* **Styling Tokens:**
  * Active Dot: `PrimaryGreen`, width expanded to `24.dp`, height `8.dp`.
  * Inactive Dot: Circle `8.dp`, White at 30% opacity.

---

## 5. Scenario & Learning Components

### `ScenarioHeader`
* **File:** `ScenarioComponents.kt`
* **Purpose:** Header toolbar on Scenario Player displaying exit button, progress bar, and retry counter badge.
* **Props:**
  * `onClose: () -> Unit`
  * `currentStep: Int`
  * `totalSteps: Int`
  * `retryCount: Int`
* **Elements:** Left `X` icon button, middle `RQLinearProgressIndicator`, right retry badge if `retryCount > 0`.

### `ChoiceCard`
* **File:** `ScenarioComponents.kt`
* **Purpose:** Interactive choice option card in Scenario Player context stages.
* **Props:**
  * `choiceText: String`
  * `isSelected: Boolean`
  * `isExplored: Boolean` — True if choice was previously selected in a failed retry attempt.
  * `onSelect: () -> Unit`
* **States & Styling:**
  * Corner: `14.dp`.
  * Default State: Glass surface, `CardBorder`.
  * Selected State: Border `2.dp` `PrimaryGreen`, background `PrimaryGreen` at 15% opacity.
  * Explored (Previous Wrong) State: Semi-transparent background, muted strikethrough/dimmed styling.

### `OutcomeBanner`
* **File:** `ScenarioComponents.kt`
* **Purpose:** Header banner displaying outcome verdict in Outcome Stage.
* **Props:**
  * `outcomeType: OutcomeType` (`SUCCESS`, `LOSS`, `WARNING`)
  * `title: String`
* **Styling Variants:**
  * `SUCCESS`: Background `SuccessGreen` (`#2ECC71`) at 15% opacity, Icon `✅`, Border `SuccessGreen`.
  * `LOSS`: Background `ErrorRed` (`#E74C3C`) at 15% opacity, Icon `❌`, Border `ErrorRed`.
  * `WARNING`: Background `WarningAmber` (`#F39C12`) at 15% opacity, Icon `⚠️`, Border `WarningAmber`.

### `SummaryCard`
* **File:** `ScenarioComponents.kt`
* **Purpose:** Structured learning summary card displaying situation recap, action items, legal provisions, and required documents.
* **Props:**
  * `summary: SummaryDataEntity`
  * `preferredLanguage: String`
  * `isSaved: Boolean`
  * `onSaveToggle: () -> Unit`
* **Elements:**
  * Title & Legal Meaning text box.
  * Action Steps Checklist (bullet points with checkmarks).
  * Required Documents Section (folder icons).
  * Bookmark Button: `RQButton` ("Save to Library 📚", +20 XP).

### `CelebrationLayer`
* **File:** `CelebrationLayer.kt`
* **Purpose:** Canvas particle explosion (confetti effect) played when scenario is completed with `SUCCESS`.
* **Props:**
  * `trigger: Boolean`
* **Behavior:** Emits 60 multi-colored falling physics particles across 2500ms duration.

---

## 6. Navigation Components

### `RightsQuestBottomBar`
* **File:** `RightsQuestBottomBar.kt`
* **Purpose:** Fixed bottom navigation bar displaying the 5 top-level destination tabs.
* **Props:**
  * `currentRoute: String?`
  * `onNavigate: (BottomNavItem) -> Unit`
* **Items (in order):**
  1. `Home` (`main/home`, Icon: `HomeOutlined`)
  2. `Learn` (`main/learn`, Icon: `SchoolOutlined`)
  3. `Library` (`main/library`, Icon: `BookmarkOutlined`)
  4. `Progress` (`main/progress`, Icon: `BarChartOutlined`)
  5. `Settings` (`main/settings`, Icon: `PersonOutlined`)
* **Styling Tokens:**
  * Background: `#0B0F0C` (Dark Navy Surface) with top border `1.dp` (`BorderDark`).
  * Active Item Tint: `PrimaryGreen` (`#22C55E`).
  * Inactive Item Tint: Muted Grey/Blue at 60% opacity.

---

## 7. Dialogs, Alerts & Empty States

### `RQEmptyState`
* **File:** `RQEmptyState.kt`
* **Purpose:** Universal empty state placeholder graphic for empty lists, search zero-results, or empty library tabs.
* **Props:**
  * `title: String`
  * `description: String`
  * `icon: String = "🔍"`
  * `actionLabel: String? = null`
  * `onAction: (() -> Unit)? = null`
* **Layout:** Centered column with large emoji graphic (64sp), title, description, and optional action button.

### `LoadingDots`
* **File:** `LoadingDots.kt`
* **Purpose:** Animated 3-dot loading indicator used during splash initialization and asynchronous processing.
* **Props:**
  * `dotSize: Dp = 7.dp`
  * `color: Color = PrimaryGreen`
* **Animation:** 3 dots executing staggered vertical translation pulse with 200ms phase offset.

---

## 8. Form Input Components

### `RQTextField`
* **File:** `RightsQuestInputs.kt`
* **Purpose:** Styled text field input for forms (Email, Password, Name, Search).
* **Props:**
  * `value: String`
  * `onValueChange: (String) -> Unit`
  * `label: String`
  * `placeholder: String`
  * `leadingIcon: ImageVector? = null`
  * `isPassword: Boolean = false`
  * `errorMessage: String? = null`
* **Styling Tokens:**
  * Background: Surface fill.
  * Focused Border: `PrimaryGreen` (`#22C55E`), `2.dp`.
  * Unfocused Border: `BorderLight` / `BorderDark`, `1.dp`.
  * Error State: Border `ErrorRed` (`#E74C3C`) with inline error label underneath.
