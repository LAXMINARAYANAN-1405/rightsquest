# Screen Inventory

This document provides a comprehensive inventory of all 15 screens in the RightsQuest Android application. Each screen specification details its purpose, navigation flows, UI hierarchy, interactive elements, forms, states, validations, and user interactions based directly on the Jetpack Compose implementation.

---

## Table of Contents
1. [Splash Screen](#1-splash-screen)
2. [Language Selection Screen](#2-language-selection-screen)
3. [Goals Selection Screen](#3-goals-selection-screen)
4. [Welcome Screen](#4-welcome-screen)
5. [Login Screen](#5-login-screen)
6. [Register Screen](#6-register-screen)
7. [Forgot Password Screen](#7-forgot-password-screen)
8. [Profile Setup Screen](#8-profile-setup-screen)
9. [Home Dashboard Screen](#9-home-dashboard-screen)
10. [Module List (Learn) Screen](#10-module-list-learn-screen)
11. [Law Detail Screen](#11-law-detail-screen)
12. [Scenario Player Screen](#12-scenario-player-screen)
13. [Library Screen](#13-library-screen)
14. [Progress Screen](#14-progress-screen)
15. [Settings Screen](#15-settings-screen)

---

### 1. Splash Screen
* **Screen Name:** `SplashScreen` (`splash`)
* **Purpose:** Initial entry point of the app. Performs session checks (verifying authentication state and onboarding completion) while displaying brand identity.
* **Entry Navigation:** App launch.
* **Exit Navigation:** 
  * If onboarding not completed $\rightarrow$ Navigates to `onboarding/language`.
  * If onboarding completed & user logged in $\rightarrow$ Navigates to `main`.
  * If onboarding completed & guest / logged out $\rightarrow$ Navigates to `welcome`.
* **Complete UI Hierarchy:**
  ```
  Box (Full screen, Background Gradient with Radial Glow)
  └── Column (Centered)
      ├── RightsQuestLogo (Scale animation 0.6 → 1.0, 110x110dp with ⚖ emoji)
      ├── Text: "RightsQuest" (Display font, 34sp, Bold, White)
      ├── Text: "Know Your Rights" (Muted Blue, 16sp, Letter spacing 2sp)
      ├── Text: "உங்கள் உரிமைகளை அறிந்துகொள்ளுங்கள்" (Tamil subtitle, 13sp)
      ├── LoadingDots (3 animated dots, staggered pulse)
      └── Text: "v1.0" (Bottom center, 11sp, 25% opacity)
  ```
* **Buttons:** None.
* **Forms / Input:** None.
* **Dialogs / Bottom Sheets:** None.
* **Empty States:** N/A.
* **Loading States:** 3 pulsing green dots (`LoadingDots`) render after an 800ms initial delay while asynchronous checks execute.
* **Error States:** Fallback navigation to `welcome` if state checking fails.
* **Validation:** None.
* **User Interactions:** Non-interactive auto-advancing screen (2000ms delay).

---

### 2. Language Selection Screen
* **Screen Name:** `LanguageSelectionScreen` (`onboarding/language`)
* **Purpose:** Allows first-time users to select their preferred interface and content language mode.
* **Entry Navigation:** `splash` (on first launch).
* **Exit Navigation:** `onboarding/goals` via "Continue" / "தொடரவும்" button.
* **Complete UI Hierarchy:**
  ```
  Box (Full screen gradient)
  └── Column (Vertical scroll, padding 24dp)
      ├── OnboardingStepIndicator (Step 1 of 2 active)
      ├── Text: "Choose Your Language" / "மொழியைத் தேர்ந்தெடுக்கவும்"
      ├── Text: "You can change this later in Settings"
      ├── Column (Vertical arrangement for Language Cards)
      │   ├── LanguageOptionCard ("English Only", 🇬🇧 icon)
      │   ├── LanguageOptionCard ("தமிழ் மட்டும்" / Tamil Only, 🇮🇳 icon)
      │   └── LanguageOptionCard ("Bilingual / இருமொழி" - English + தமிழ், 🌐 icon, Default)
      └── RQButton: "Continue" (Primary Green, 54dp height)
  ```
* **Buttons:**
  * **Language Option Cards:** Interactive selectable cards with 16dp corners, 1dp border (Primary Green when selected).
  * **Continue Button:** Primary solid button. Saves selection to `UserPreferencesStore`.
* **Forms / Input:** Radio selection of language mode (`en`, `ta`, `both`).
* **Dialogs / Bottom Sheets:** None.
* **Empty States:** N/A.
* **Loading States:** None.
* **Error States:** None.
* **Validation:** Defaults to "Bilingual" mode if user makes no explicit selection.
* **User Interactions:** Tap language card to update active selection state with haptic feedback; tap Continue to save preference and proceed.

---

### 3. Goals Selection Screen
* **Screen Name:** `GoalsSelectionScreen` (`onboarding/goals`)
* **Purpose:** Captures the user's primary legal learning objectives to personalize recommendations.
* **Entry Navigation:** `onboarding/language`.
* **Exit Navigation:** 
  * Back button $\rightarrow$ `onboarding/language`.
  * "Get Started" / "தொடங்குவோம்" button $\rightarrow$ `welcome`.
* **Complete UI Hierarchy:**
  ```
  Box (Full screen gradient)
  └── Column (Vertical scroll, padding 24dp)
      ├── TopBar (Back IconButton)
      ├── OnboardingStepIndicator (Step 2 of 2 active)
      ├── Text: "What are your learning goals?"
      ├── Text: "Select all topics you wish to explore"
      ├── Column (Goal Chip Options)
      │   ├── GoalCard ("Tenant Rights & Eviction Protection", 🏠)
      │   ├── GoalCard ("Workplace & Minimum Wage Laws", 💼)
      │   ├── GoalCard ("Consumer Protection & Refund Rights", 🛍️)
      │   └── GoalCard ("POSH & Workplace Safety Rights", 🛡️)
      └── RQButton: "Get Started" (Enabled when $\ge 1$ goal selected)
  ```
* **Buttons:**
  * **Back Icon Button:** Navigates back.
  * **Goal Cards:** Toggleable cards (Multi-select).
  * **Get Started Button:** Primary CTA; disabled if zero goals selected.
* **Forms / Input:** Multi-select toggle buttons for legal interest categories.
* **Dialogs / Bottom Sheets:** None.
* **Empty States:** None.
* **Loading States:** None.
* **Error States:** Toast notification if user attempts to submit without selecting at least one goal.
* **Validation:** Minimum 1 goal selected required to enable primary CTA.
* **User Interactions:** Tap goal cards to toggle selection state; tap Get Started to save goals and proceed.

---

### 4. Welcome Screen
* **Screen Name:** `WelcomeScreen` (`welcome`)
* **Purpose:** Main entry decision gate offering Create Account, Sign In, or Guest Mode access.
* **Entry Navigation:** `onboarding/goals` or logged-out session reset.
* **Exit Navigation:**
  * "Create Account" $\rightarrow$ `register`.
  * "Sign In" $\rightarrow$ `login`.
  * "Continue as Guest" $\rightarrow$ `main`.
* **Complete UI Hierarchy:**
  ```
  Box (Full screen gradient)
  └── Column (Centered padding 24dp)
      ├── Hero Section
      │   ├── RightsQuestLogo (90x90dp)
      │   ├── Text: "Empower Yourself with Legal Knowledge"
      │   └── Text: "Learn your constitutional and statutory rights through real-world scenarios."
      └── Actions Section (Bottom aligned)
          ├── RQButton: "Create Account" (Primary Green solid)
          ├── RQSecondaryButton: "Sign In" (Outlined)
          └── TextButton: "Continue as Guest" (Muted text)
  ```
* **Buttons:**
  * `Create Account` (Primary Green, solid).
  * `Sign In` (Outlined, 1.5dp border).
  * `Continue as Guest` (Text button).
* **Forms / Input:** None.
* **Dialogs / Bottom Sheets:** None.
* **Empty States:** N/A.
* **Loading States:** None.
* **Error States:** None.
* **Validation:** None.
* **User Interactions:** Direct single-tap navigation actions to corresponding auth or guest destinations.

---

### 5. Login Screen
* **Screen Name:** `LoginScreen` (`login`)
* **Purpose:** Authenticates existing users via Email/Password or Google Sign-In.
* **Entry Navigation:** `welcome` or `register` ("Sign In" link).
* **Exit Navigation:**
  * Successful authentication $\rightarrow$ `main` (clears backstack).
  * "Register" link $\rightarrow$ `register`.
  * "Forgot Password?" $\rightarrow$ `forgot_password`.
* **Complete UI Hierarchy:**
  ```
  Box (Light / Dark Adaptive Background)
  └── Column (Scrollable, max-width 450dp)
      ├── Header (RightsQuest Logo + Title: "Welcome Back")
      ├── Card Surface (Auth Container)
      │   ├── RQTextField (Email Address input, Leading Icon)
      │   ├── RQTextField (Password input, Trailing Toggle Visibility Icon)
      │   ├── TextButton ("Forgot Password?", Right-aligned)
      │   ├── RQButton ("Sign In", Primary Green, Loading state supported)
      │   ├── Row (Divider with "OR")
      │   └── RQOutlinedButton ("Sign in with Google", Google G Icon)
      └── Row (Footer: "Don't have an account? Register")
  ```
* **Buttons:**
  * `Sign In` (Primary CTA, shows spinner during authentication).
  * `Google Sign-In` (Triggers Firebase Google Credential provider).
  * `Forgot Password?` (Text button).
  * `Register` (Text link).
* **Forms / Input:**
  * Email Field: Type `Email`, required, pattern validation.
  * Password Field: Type `Password`, toggleable visibility.
* **Dialogs / Bottom Sheets:** Error Alert Dialog if authentication credentials fail.
* **Empty States:** N/A.
* **Loading States:** Full button spinner overlay + form input disable state during network auth.
* **Error States:** Inline helper text under inputs or snackbar for network/credential errors.
* **Validation:** Validates email formatting (`@` and domain check) and non-empty password before dispatching request.
* **User Interactions:** Text input entry, password visibility toggle, CTA submission, alternative social login trigger.

---

### 6. Register Screen
* **Screen Name:** `RegisterScreen` (`register`)
* **Purpose:** Registers new user accounts with Name, Email, and Password.
* **Entry Navigation:** `welcome` or `login` ("Register" link).
* **Exit Navigation:**
  * Successful registration $\rightarrow$ `profile_setup`.
  * "Already have an account?" $\rightarrow$ `login`.
* **Complete UI Hierarchy:**
  ```
  Box (Adaptive Background)
  └── Column (Scrollable, max-width 450dp)
      ├── Header (Logo + Title: "Create Account")
      ├── Form Card
      │   ├── RQTextField (Full Name)
      │   ├── RQTextField (Email Address)
      │   ├── RQTextField (Password)
      │   ├── RQTextField (Confirm Password)
      │   ├── RQButton ("Create Account", Primary Green)
      │   └── RQOutlinedButton ("Sign up with Google")
      └── Row (Footer: "Already have an account? Sign In")
  ```
* **Buttons:**
  * `Create Account` (Primary CTA).
  * `Google Sign-Up` (Outlined CTA).
  * `Sign In Link` (Text button).
* **Forms / Input:**
  * Full Name (Text, non-empty validation).
  * Email (Email type, pattern validation).
  * Password (Minimum 6 characters requirement).
  * Confirm Password (Must match Password field).
* **Dialogs / Bottom Sheets:** Error dialog for duplicate email / network failure.
* **Empty States:** N/A.
* **Loading States:** Button loading spinner state.
* **Error States:** Inline field error messages for mismatching passwords or weak passwords.
* **Validation:** Non-blank name, valid email format, minimum 6-character password length, password match confirmation.
* **User Interactions:** Typing input, validation checking on submit, account creation call.

---

### 7. Forgot Password Screen
* **Screen Name:** `ForgotPasswordScreen` (`forgot_password`)
* **Purpose:** Dispatches password reset emails via Firebase Authentication.
* **Entry Navigation:** `login` ("Forgot Password?" link).
* **Exit Navigation:** Back arrow / "Return to Sign In" $\rightarrow$ `login`.
* **Complete UI Hierarchy:**
  ```
  Box (Adaptive Background)
  └── Column (Scrollable, max-width 450dp)
      ├── TopBar (Back Button)
      ├── Header ("Reset Password", Description text)
      ├── RQTextField (Registered Email)
      ├── RQButton ("Send Reset Link")
      └── Success Card (Appears after submission: "Reset link sent! Check your inbox.")
  ```
* **Buttons:**
  * `Back Button` (Top left icon).
  * `Send Reset Link` (Primary CTA).
  * `Back to Login` (Secondary CTA after success).
* **Forms / Input:** Email input field.
* **Dialogs / Bottom Sheets:** None.
* **Empty States:** None.
* **Loading States:** Primary button spinner.
* **Error States:** Inline error if email not found or invalid format.
* **Validation:** Valid email format requirement.
* **User Interactions:** Enter email, press send reset link, receive confirmation state.

---

### 8. Profile Setup Screen
* **Screen Name:** `ProfileSetupScreen` (`profile_setup`)
* **Purpose:** Initial post-registration profile customization (Language preference & legal interest selection).
* **Entry Navigation:** `register` (immediately upon account creation).
* **Exit Navigation:** "Complete Setup" $\rightarrow$ `main` (clears backstack).
* **Complete UI Hierarchy:**
  ```
  Box (Adaptive Background)
  └── Column (Padding 24dp)
      ├── Header ("Customize Your Experience")
      ├── Language Selection Section (English / Tamil / Bilingual)
      ├── Preferred Topics Chips (Multi-select legal areas)
      └── RQButton ("Complete Setup & Start Learning")
  ```
* **Buttons:**
  * Language option chips.
  * Topic preference chips.
  * `Complete Setup` (Primary CTA).
* **Forms / Input:** Preference selection chips.
* **Dialogs / Bottom Sheets:** None.
* **Empty States:** None.
* **Loading States:** Saving spinner.
* **Error States:** None.
* **Validation:** Default choices auto-populated.
* **User Interactions:** Select options and tap finish to write initial profile metadata to Firestore & Room.

---

### 9. Home Dashboard Screen
* **Screen Name:** `HomeScreen` (`main/home`)
* **Purpose:** Central user dashboard showcasing current streak, total XP, legal literacy rank, recommended next scenario, law categories, recent activity, and daily tip.
* **Entry Navigation:** Main bottom navigation tab `Home`.
* **Exit Navigation:**
  * Tap Category / Law Card $\rightarrow$ `module/{moduleId}`.
  * Tap Recommended Scenario CTA $\rightarrow$ `scenario/{scenarioId}`.
  * Tap Nav Tab $\rightarrow$ Other bottom navigation screens.
* **Complete UI Hierarchy:**
  ```
  Box (Full screen gradient + Radial glow)
  └── LazyColumn (Max width 650dp constraint)
      ├── 1. Top Greeting Bar (Hi [Name] 👋 + Avatar)
      ├── 2. Dashboard Stats Card
      │   ├── Left Column: 🔥 Streak Counter (Orange 32sp, ExtraBold)
      │   ├── Middle Divider
      │   └── Right Column: ⚡ Total XP & Legal Rank Title
      ├── 3. Literacy Rank Progress Banner
      │   ├── Level Badge & Title ("Rights Explorer")
      │   ├── LinearProgressIndicator (Primary Green, 600ms animated width)
      │   └── Literacy Score Percentage ("35% Completed")
      ├── 4. Recommended Next Scenario Card (Dynamic Adaptive Recommendation)
      │   ├── Badge: "RECOMMENDED FOR YOU"
      │   ├── Scenario Title & Category Icon
      │   └── RQButton ("Start Scenario $\rightarrow$")
      ├── 5. Explore Law Categories (Horizontal Scroll / Grid)
      │   ├── Rent & Tenancy Law (🏠)
      │   ├── Wage & Salary Law (💼)
      │   ├── Consumer Protection Law (🛍️)
      │   └── POSH Act (🛡️)
      ├── 6. Daily Legal Fact / Tip Card (Lightbulb icon 💡)
      └── 7. Recent Activity List (Last 3 completions / badges earned)
  ```
* **Buttons:**
  * `Start Scenario` CTA button on recommended card.
  * `Category Cards` (Clickable surfaces with ripple effect).
  * `Avatar Icon` (Navigates to Profile / Settings).
* **Forms / Input:** None.
* **Dialogs / Bottom Sheets:** None.
* **Empty States:** `Recent Activity` section displays `RQEmptyState` ("No recent activity yet. Start your first scenario!") if user has zero history.
* **Loading States:** Shimmer skeletons for stats and recommendation cards while loading Room database state.
* **Error States:** Fallback default text if user profile sync fails.
* **Validation:** None.
* **User Interactions:** Scroll dashboard vertical list, horizontal category swipe, click scenario card to jump directly into scenario player.

---

### 10. Module List (Learn) Screen
* **Screen Name:** `ModuleListScreen` (`main/learn`)
* **Purpose:** Browse all available legal modules/categories, filter by difficulty or completion status, and search categories.
* **Entry Navigation:** Bottom nav tab `Learn`.
* **Exit Navigation:** Tap any Module Card $\rightarrow$ `module/{moduleId}`.
* **Complete UI Hierarchy:**
  ```
  Box (Gradient Background)
  └── Column (Padding 16dp)
      ├── Header Title: "Legal Learning Modules"
      ├── Search Bar (Filter modules by title/description)
      ├── Filter Chips (All, Beginner, Intermediate, Advanced, Completed)
      └── LazyColumn (Module Cards)
          └── CategoryModuleCard (Repeated for 4 categories)
              ├── Icon & Category Title
              ├── Description (Bilingual)
              ├── Progress Bar (e.g., "3/5 Scenarios Completed")
              ├── Level Badge ("Beginner" / "Intermediate")
              └── Action Arrow ($\rightarrow$)
  ```
* **Buttons:**
  * `Filter Chips` (Filter state selection).
  * `Module Cards` (Clickable card rows).
* **Forms / Input:** Search query text input field with clear button (`X`).
* **Dialogs / Bottom Sheets:** None.
* **Empty States:** `RQEmptyState` ("No modules match your search filter") when search query yields 0 results.
* **Loading States:** Shimmer card list.
* **Error States:** None.
* **Validation:** None.
* **User Interactions:** Type search text, tap category filters, click category card to open Law Detail screen.

---

### 11. Law Detail Screen
* **Screen Name:** `LawDetailScreen` (`module/{moduleId}`)
* **Purpose:** Displays detailed overview of a specific law category, legal articles list, and all scenarios under that category with lock/unlock status.
* **Entry Navigation:** `main/home` or `main/learn` category click.
* **Exit Navigation:**
  * Back Arrow $\rightarrow$ Pop backstack.
  * Scenario Item Click $\rightarrow$ `scenario/{scenarioId}`.
* **Complete UI Hierarchy:**
  ```
  Box (Gradient Background)
  └── LazyColumn
      ├── Top App Bar (Back Button + Category Title + Share Icon)
      ├── Category Hero Header Card
      │   ├── Large Emoji Icon (e.g., 🏠)
      │   ├── Title (English & Tamil vertical stack)
      │   ├── Full Legal Overview Description
      │   └── Category Completion Progress (e.g., "60% Complete")
      ├── Key Provisions / Legal Facts Accordion Section
      └── Scenarios List Header ("Scenarios (5)")
          └── ScenarioItemCard (x5)
              ├── Status Icon (Checkmark Green if done, Play Blue if active, Lock if locked)
              ├── Scenario Title
              ├── Est. Time ("3 mins") & XP ("+100 XP")
              └── Action Button ("Play" / "Review")
  ```
* **Buttons:**
  * `Back Button` (Top left).
  * `Play / Review Scenario` Button.
  * `Expandable Legal Provisions` Accordion toggles.
* **Forms / Input:** None.
* **Dialogs / Bottom Sheets:** Lock Notice Dialog if user taps a locked scenario before completing prerequisites.
* **Empty States:** N/A.
* **Loading States:** Shimmer skeleton loading state while querying `ScenarioDao` for category scenarios.
* **Error States:** Screen error state if `moduleId` is invalid.
* **Validation:** Unlocking rules: Scenarios are unlocked sequentially or freely based on category setup.
* **User Interactions:** Scroll law overview, expand legal facts, launch target scenario.

---

### 12. Scenario Player Screen
* **Screen Name:** `ScenarioPlayerScreen` (`scenario/{scenarioId}`)
* **Purpose:** Interactive scenario engine screen executing branching choices, decision outcomes, learning recaps, and summary bookmarking.
* **Entry Navigation:** `main/home`, `module/{moduleId}`, or completed scenario recommendation link.
* **Exit Navigation:**
  * Close (`X`) Icon $\rightarrow$ Pop backstack.
  * Finish Button on Completed Screen $\rightarrow$ Return to `module/{moduleId}`.
  * Next Recommended Scenario $\rightarrow$ Re-launches `scenario/{nextScenarioId}`.
* **Complete UI Hierarchy:**
  ```
  Box (Gradient Background)
  ├── 1. Scenario Header Bar
  │   ├── Close Button (X)
  │   ├── LinearProgressIndicator (Step X of Y)
  │   └── Retry Counter Badge (if retry > 0)
  ├── 2. Main Stage Content Area (Switchable by ScenarioUiState)
  │   ├── STATE A: ContextStage
  │   │   ├── Situation Card (Scenario narrative in English & Tamil)
  │   │   └── Choice Options Cards (c1, c2, c3 list with radio/card layout)
  │   ├── STATE B: OutcomeStage
  │   │   ├── Outcome Banner (SUCCESS Green / LOSS Red / WARNING Amber)
  │   │   ├── Outcome Title & Explanation Text
  │   │   └── Learning Note Box (Legal citation reference)
  │   ├── STATE C: SummaryStage
  │   │   ├── Summary Card Title
  │   │   ├── Situation Overview
  │   │   ├── Action Steps List (Checkmark bullets)
  │   │   ├── Required Documents List (Document icons)
  │   │   └── Bookmark Summary Button (Save to Library, +20 XP)
  │   └── STATE D: CompletedStage
  │       ├── Celebration Layer (Confetti animation overlay)
  │       ├── Trophy Graphic & "Scenario Completed!" Title
  │       ├── XP Earned Card (+100 XP Count-up animation)
  │       ├── New Legal Rank Banner (if rank level increased)
  │       └── Action Buttons ("Next Recommended Scenario" / "Return to Law Overview")
  └── 3. Bottom Sticky Action Bar
      ├── Context Stage: "Submit Answer" (Enabled when choice selected)
      ├── Outcome Stage: "Continue" (Success $\rightarrow$ Summary; Loss/Warning $\rightarrow$ Retry)
      └── Summary Stage: "Complete Module" (Triggers completion XP & analytics)
  ```
* **Buttons:**
  * `Close Button` (`X`).
  * `Choice Cards` (Selectable choice cards).
  * `Submit Answer` (Bottom primary button).
  * `Continue` (Outcome transition CTA).
  * `Bookmark Summary` (Saves summary to Room database, +20 XP).
  * `Complete Module` / `Finish` CTA.
  * `Next Recommended Scenario` CTA.
* **Forms / Input:** Single-choice radio selection card group.
* **Dialogs / Bottom Sheets:** Confirmation dialog on `X` click ("Quit Scenario? Progress in this session will be lost.").
* **Empty States:** Error UI if scenario data fails to parse.
* **Loading States:** Full screen loading spinner when parsing scenario JSON or loading Room data.
* **Error States:** Broken branch error screen if next stage ID fails graph lookup.
* **Validation:** Requires choice selection before enabling `Submit Answer`.
* **User Interactions:** Select choice option, submit answer, read outcome explanation, continue to summary/retry, bookmark summary, view completed celebration, navigate to next scenario.

---

### 13. Library Screen
* **Screen Name:** `LibraryScreen` (`main/library`)
* **Purpose:** Offline-accessible repository of legal terms, constitutional articles, and user's bookmarked scenario summaries.
* **Entry Navigation:** Bottom nav tab `Library`.
* **Exit Navigation:** Tap article row $\rightarrow$ Opens Article Detail view / modal.
* **Complete UI Hierarchy:**
  ```
  Box (Gradient Background)
  └── Column (Padding 16dp)
      ├── Top Header: "Legal Reference Library"
      ├── Tab Row ("Articles & Terms" vs. "Saved Summaries")
      ├── Search Bar ("Search legal terms, acts, or saved summaries...")
      ├── Category Filter Pills (Criminal, Civil, Constitutional, Labor, Consumer, POSH)
      └── Content Area
          ├── TAB 1: Articles List (LazyColumn of Legal Terms & Constitutional Articles)
          └── TAB 2: Saved Summaries List
              └── SavedSummaryCard (xN)
                  ├── Category Badge & Scenario Title
                  ├── Bookmarked Date
                  ├── Action Buttons (Read Summary, Delete Bookmark)
  ```
* **Buttons:**
  * `Tab Toggles` ("Articles" / "Saved Summaries").
  * `Category Pills` (Filter chips).
  * `Delete Bookmark` (Trash icon on saved summary).
* **Forms / Input:** Search text input with clear button.
* **Dialogs / Bottom Sheets:** Delete Confirmation Dialog ("Remove summary from saved library?").
* **Empty States:** 
  * Saved Summaries Tab Empty: `RQEmptyState` ("No saved summaries yet. Bookmark summaries after completing scenarios!")
  * Search Empty: `RQEmptyState` ("No articles match your query").
* **Loading States:** Shimmer rows for articles and summaries.
* **Error States:** None.
* **Validation:** None.
* **User Interactions:** Switch library tabs, search terms, filter categories, expand article definitions, view bookmarked summaries, delete saved summaries.

---

### 14. Progress Screen
* **Screen Name:** `ProgressScreen` (`main/progress`)
* **Purpose:** Comprehensive user analytics screen showing literacy score, XP breakdown, daily streak history, badge achievements, and category completion percentages.
* **Entry Navigation:** Bottom nav tab `Progress`.
* **Exit Navigation:** Tap badge $\rightarrow$ Displays Badge Detail Modal.
* **Complete UI Hierarchy:**
  ```
  Box (Gradient Background)
  └── LazyColumn (Max width 650dp)
      ├── 1. Header: "Your Learning Progress"
      ├── 2. Literacy Rank Card
      │   ├── Overall Literacy Score (e.g., "45%")
      │   ├── Current Rank Title ("Rights Explorer" / "உரிமை ஆய்வாளர்", Level 3 of 6)
      │   └── Progress Bar to Next Rank Level (6 Rank Tiers: Beginner, Aware Citizen, Rights Explorer, Legal Advocate, Rights Defender, Justice Guardian)
      ├── 3. Key Stats Grid (4 Cards)
      │   ├── Card 1: ⚡ Total XP
      │   ├── Card 2: 🔥 Current Streak
      │   ├── Card 3: 🎓 Scenarios Completed
      │   └── Card 4: 📚 Summaries Saved
      ├── 4. Category Breakdown Progress Bars
      │   ├── Rent & Tenancy Law (4/5 Completed - 80%)
      │   ├── Wage & Salary Law (2/5 Completed - 40%)
      │   ├── Consumer Protection Law (3/5 Completed - 60%)
      │   └── POSH Act (1/5 Completed - 20%)
      └── 5. Badges & Achievements Grid (11 Badges)
          └── AchievementBadgeCard (Locked grey 40% opacity / Unlocked vibrant green icon: first_scenario, sharp_mind, second_chance, persistent_learner, rent_defender, wage_warrior, consumer_expert, posh_protector, summary_keeper, seven_day_streak, ten_scenarios)
  ```
* **Buttons:**
  * `Achievement Badges` (Clickable to inspect unlocked criteria).
* **Forms / Input:** None.
* **Dialogs / Bottom Sheets:** Badge Details Bottom Sheet / Dialog showing badge icon, title, description, and unlocked timestamp.
* **Empty States:** Unearned badges render in semi-transparent locked state (40% opacity).
* **Loading States:** Shimmer skeleton for analytics cards.
* **Error States:** None.
* **Validation:** None.
* **User Interactions:** View detailed stats, scroll category progress bars, tap achievement badges for detail modals.

---

### 15. Settings Screen
* **Screen Name:** `SettingsScreen` (`main/settings`)
* **Purpose:** User account management, language preference toggles, dark mode overrides, notification controls, and sign out / data reset.
* **Entry Navigation:** Bottom nav tab `Settings` or Profile icon.
* **Exit Navigation:** Sign Out $\rightarrow$ `welcome` (clears backstack).
* **Complete UI Hierarchy:**
  ```
  Box (Gradient Background)
  └── LazyColumn (Padding 16dp, max width 650dp)
      ├── 1. Profile Summary Card (Avatar, Name, Email, Member Since)
      ├── 2. Preferences Section
      │   ├── Language Preference Setting (English / Tamil / Bilingual dropdown)
      │   ├── Dark Mode Toggle (System Default / Dark / Light switch)
      │   └── Daily Notification Reminder Switch (Time Picker)
      ├── 3. Content Management Section
      │   ├── Refresh Offline Database Button (Triggers Worker sync)
      │   └── Clear Cache Button
      ├── 4. Account Actions
      │   ├── RQButton ("Sign Out", Destructive Red styling)
      │   └── TextButton ("Reset All Progress", Destructive Red)
      └── 5. About Section (App Version v1.0, Terms of Service, Privacy Policy)
  ```
* **Buttons:**
  * `Language Segmented Buttons`.
  * `Dark Mode Switch`.
  * `Notification Switch`.
  * `Refresh Offline Data` Button.
  * `Sign Out` Button (Destructive red outline).
  * `Reset All Progress` Button (Destructive red text).
* **Forms / Input:** Switches, Segmented Buttons, Time Picker input.
* **Dialogs / Bottom Sheets:** 
  * Sign Out Confirmation Dialog ("Are you sure you want to sign out?").
  * Reset Progress Danger Dialog ("Warning: This will permanently delete all completed scenarios, XP, and badges. Proceed?").
* **Empty States:** N/A.
* **Loading States:** Processing spinner during data clear or sign out.
* **Error States:** None.
* **Validation:** Danger dialog confirmation check.
* **User Interactions:** Toggle dark mode, switch language, manage notifications, refresh offline seed data, confirm sign out or reset.
