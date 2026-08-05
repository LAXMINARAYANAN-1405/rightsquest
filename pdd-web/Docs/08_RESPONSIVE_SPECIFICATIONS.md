# Web Responsive Adaptation Specifications

This document defines how every screen in the RightsQuest application translates from the mobile implementation to a modern, responsive web application. It specifies what must remain identical in behavior and branding, and what layout adaptations must occur across Mobile, Tablet, and Desktop viewports.

---

## 1. Universal Responsive Layout Principles

### Viewport Breakpoints
* **Mobile Viewport:** `< 600px` (Single column layout matching Android experience).
* **Tablet Viewport:** `600px – 1024px` (2-column grids, expanded card container widths).
* **Desktop Viewport:** `> 1024px` (Multi-column dashboard layouts, left navigation sidebar).

### Global Structural Adaptations
1. **Navigation Shell:**
   * **Mobile (`< 600px`):** Bottom Navigation Bar (`RightsQuestBottomBar`) with 5 tabs.
   * **Desktop/Tablet (`> 600px`):** Fixed Left Navigation Sidebar (`Sidebar` / `NavigationRail`) featuring app logo, tab list with labels, user profile summary, and collapse toggle.
2. **Container Constraints:**
   * Dashboard & Content Screens: Max content width constrained to `1200px` and horizontally centered (`margin: 0 auto`).
   * Auth & Form Screens: Form cards constrained to `450px – 500px` centered cards with glassmorphism surface styling.

---

## 2. Screen-by-Screen Responsive Adaptations

### 1. Splash Screen
* **What Remains Identical:** Logo scale bounce animation, app title, English & Tamil taglines, version label.
* **Responsive Adaptations:**
  * Centered in full-height flexbox viewport (`100vh`).
  * Card container max-width capped at `450px` on desktop.

### 2. Language Selection Screen
* **What Remains Identical:** Language mode options ("English Only", "Tamil Only", "Bilingual"), flag icons, single-tap selection, continue CTA.
* **Responsive Adaptations:**
  * **Mobile:** 3 vertically stacked option cards.
  * **Tablet / Desktop:** 3-column horizontal grid of language cards (`grid-template-columns: repeat(3, 1fr)`). Max container width `800px`.

### 3. Goals Selection Screen
* **What Remains Identical:** Step indicator, legal goal topic chips, multi-select toggles, "Get Started" CTA.
* **Responsive Adaptations:**
  * **Mobile:** Single column stack of 4 goal cards.
  * **Tablet / Desktop:** 2x2 grid layout of goal cards. Max container width `800px`.

### 4. Welcome Screen
* **What Remains Identical:** Logo, tagline, Create Account primary button, Sign In secondary button, Guest mode text link.
* **Responsive Adaptations:**
  * **Mobile:** Single column vertically stacked hero + action buttons.
  * **Desktop (`> 1024px`):** 2-column split-screen layout:
    * Left Column (50%): Hero branding graphics, radial glow background, tagline.
    * Right Column (50%): Centered card container housing auth CTAs.

### 5. Login Screen
* **What Remains Identical:** Email/Password input fields, validation error triggers, password visibility toggle, Google Sign-In button, forgot password link.
* **Responsive Adaptations:**
  * **Mobile:** Full width form padding.
  * **Desktop:** Centered floating card (`450px` width) with glassmorphism surface, 1dp border, and subtle drop shadow (`box-shadow`).

### 6. Register Screen
* **What Remains Identical:** Name, Email, Password, Confirm Password fields, validation rules, Google sign-up button.
* **Responsive Adaptations:**
  * **Mobile:** Full width scrollable form.
  * **Desktop:** Centered floating card (`480px` width) with smooth entrance animation.

### 7. Forgot Password Screen
* **What Remains Identical:** Email input field, send reset link CTA, success confirmation message.
* **Responsive Adaptations:**
  * **Desktop:** Centered floating card (`450px` width).

### 8. Profile Setup Screen
* **What Remains Identical:** Language mode selection, legal goal topic chips, "Complete Setup" CTA.
* **Responsive Adaptations:**
  * **Desktop:** 2-column layout: Left column for language selection; Right column for topic chips. Max width `850px`.

### 9. Home Dashboard Screen
* **What Remains Identical:** Greeting, streak counter, XP stat card, literacy rank progress banner, recommended scenario card, law category cards, daily tip, recent activity feed.
* **Responsive Adaptations:**
  * **Mobile:** Single scrollable column.
  * **Desktop (`> 1024px`):** 2-Column Dashboard Layout (Max width `1200px`):
    * **Left Main Column (65%):** Top Greeting, Streak & XP Stats Banner, Recommended Next Scenario Card, Law Categories Grid (2x2).
    * **Right Sidebar Column (35%):** Literacy Rank Progress Banner, Daily Legal Tip Card, Recent Activity Stream.

### 10. Module List (Learn) Screen
* **What Remains Identical:** Header title, search input, category filter chips, module card progress indicators.
* **Responsive Adaptations:**
  * **Mobile:** Single column module list.
  * **Tablet:** 2-column grid (`2x2`).
  * **Desktop:** 4-column horizontal card grid (`1x4` row layout for the 4 categories). Full-width top search bar.

### 11. Law Detail Screen
* **What Remains Identical:** Category hero banner, completion progress bar, legal provisions accordion, 5 scenarios list with status badges and Play buttons.
* **Responsive Adaptations:**
  * **Mobile:** Vertical scrollable list.
  * **Desktop (`> 1024px`):** 2-Column Split View:
    * **Left Column (40%):** Category Hero Overview & Expandable Legal Provisions Accordion.
    * **Right Column (60%):** Scenarios List with direct action CTA buttons.

### 12. Scenario Player Screen
* **What Remains Identical:** Scenario narrative text (EN + TA), 3 choice option cards, outcome verdict banners, learning recap summary, checklist, celebration confetti layer, retry mechanics.
* **Responsive Adaptations:**
  * **Mobile:** Vertical stage sequence.
  * **Desktop (`> 1024px`):** Split-Screen Scenario Workbench (Max width `1100px`):
    * **Left Column (50%):** Scenario Header Progress, Situation Narrative Box, and legal context graphic.
    * **Right Column (50%):** Choice Option Cards, Submit CTA, Outcome Explanation Banners, and Sticky Action Bar.

### 13. Library Screen
* **What Remains Identical:** Articles tab, saved summaries tab, search input, category filter chips, bookmarked summary cards, bookmark deletion action.
* **Responsive Adaptations:**
  * **Mobile:** Tabbed switcher between Articles and Saved Summaries.
  * **Desktop (`> 1024px`):** 2-Column Dual View (Eliminates tab switching):
    * **Left Column (50%):** Legal Articles & Terms Search.
    * **Right Column (50%):** Saved Summaries & Bookmarked Recaps list.

### 14. Progress Screen
* **What Remains Identical:** Literacy score banner, 4 key stat cards (XP, Streak, Completed, Saved), category progress bars, 10 achievement badges.
* **Responsive Adaptations:**
  * **Mobile:** Single column stack.
  * **Tablet / Desktop:** 4-column key stats grid; 5-column achievement badges grid (`grid-template-columns: repeat(5, 1fr)`).

### 15. Settings Screen
* **What Remains Identical:** Profile card, language preference toggle, dark mode switch, notification controls, offline sync CTA, sign out & reset danger buttons.
* **Responsive Adaptations:**
  * **Mobile:** Single column settings list.
  * **Desktop (`> 1024px`):** 2-Column Form Layout:
    * Left Column: Profile Summary & App Preferences (Language, Theme, Notifications).
    * Right Column: Content Management, Data Sync, Sign Out & Danger Actions. Max width `900px`.
