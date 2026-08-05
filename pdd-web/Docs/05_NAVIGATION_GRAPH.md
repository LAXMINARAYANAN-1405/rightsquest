# Application Navigation Graph Specification

This document details the complete navigation graph, route definitions, graph nesting structures, transition animations, backstack management rules, and argument passing across the RightsQuest application.

---

## 1. Complete Route Inventory

| Android Route String | Next.js Web URL Route | Screen Composable / Component | Bottom / Side Nav Visible | Access Gate | Description |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `splash` | `/splash` / `/` | `SplashScreen` / `ClientSplashGuard` | No | Public | Initial splash & session checker |
| `onboarding` | `/onboarding` | *(Nested NavGraph)* | No | Public | Onboarding parent graph |
| `onboarding/language` | `/onboarding/language` | `LanguageSelectionScreen` | No | Public | Language mode selection (Step 1) |
| `onboarding/goals` | `/onboarding/goals` | `GoalsSelectionScreen` | No | Public | Legal goal chips selection (Step 2) |
| `welcome` | `/welcome` | `WelcomeScreen` | No | Public | Entry decision gate (Auth / Guest) |
| `login` | `/login` | `LoginScreen` | No | Public | Email/Password & Google login |
| `forgot_password` | `/forgot-password` | `ForgotPasswordScreen` | No | Public | Password reset email dispatcher |
| `register` | `/register` | `RegisterScreen` | No | Public | Account creation form |
| `profile_setup` | `/profile-setup` | `ProfileSetupScreen` | No | Authenticated | Post-registration profile customizer |
| `main` | `/` (Main Layout) | `MainNavHost` / `(main) Layout` | Yes | Public / Auth | Parent graph for 5 main tabs |
| `main/home` | `/home` | `HomeScreen` | Yes | Public / Auth | Dashboard overview screen |
| `main/learn` | `/learn` | `ModuleListScreen` | Yes | Public / Auth | Modules catalog & search screen |
| `main/library` | `/library` | `LibraryScreen` | Yes | Public / Auth | Reference terms & saved summaries |
| `main/progress` | `/progress` | `ProgressScreen` | Yes | Public / Auth | User analytics, XP & badges |
| `main/settings` | `/settings` | `SettingsScreen` | Yes | Public / Auth | App settings, language & sign out |
| `module/{moduleId}` | `/learn/[moduleId]` | `LawDetailScreen` | Desktop Yes / Mobile No | Public / Auth | Category overview & scenario list |
| `library/{articleId}` | `/library/[articleId]` | `ArticleDetailScreen` | Desktop Yes / Mobile No | Public / Auth | Full legal article detail |
| `scenario/{scenarioId}`| `/scenario/[scenarioId]`| `ScenarioPlayerScreen` | No | Public / Auth | Interactive scenario engine |

---

## 2. Navigation Architecture Diagram

```mermaid
flowchart TD
    Splash["splash"] -->|Onboarding Needed| OnbLang["onboarding/language"]
    Splash -->|Logged In| Main["main (Dashboard Graph)"]
    Splash -->|Guest / Logged Out| Welcome["welcome"]
    
    subgraph OnboardingGraph ["onboarding (Nested Graph)"]
        OnbLang -->|Continue| OnbGoals["onboarding/goals"]
        OnbGoals -->|Complete| Welcome
    end
    
    Welcome -->|Sign In| Login["login"]
    Welcome -->|Create Account| Register["register"]
    Welcome -->|Guest Mode| Main
    
    Login -->|Success| Main
    Login -->|Forgot Pass| ForgotPass["forgot_password"]
    Register -->|Success| ProfileSetup["profile_setup"]
    ProfileSetup -->|Complete| Main
    
    subgraph MainNavHost ["main (Bottom Navigation)"]
        HomeTab["main/home"]
        LearnTab["main/learn"]
        LibraryTab["main/library"]
        ProgressTab["main/progress"]
        SettingsTab["main/settings"]
    end
    
    HomeTab -->|Select Law| ModuleDetail["module/{moduleId}"]
    LearnTab -->|Select Law| ModuleDetail
    HomeTab -->|Start Scenario| ScenarioPlayer["scenario/{scenarioId}"]
    ModuleDetail -->|Play Scenario| ScenarioPlayer
    
    ScenarioPlayer -->|Finish / Complete| ModuleDetail
    SettingsTab -->|Sign Out| Welcome
```

---

## 3. Detailed Route Specifications & Transitions

### Root Navigation Graph (`RightsQuestNavHost`)

#### 1. `splash`
* **Nav Action:** On completion of 2000ms delay and session check:
  * `navController.navigate(targetRoute) { popUpTo("splash") { inclusive = true } }`
* **Transition:** Fade in/out.

#### 2. `onboarding/language` $\rightarrow$ `onboarding/goals` $\rightarrow$ `welcome`
* **Forward Transition:** Horizontal slide in from right (`slideIntoContainer(SlideDirection.Start, tween(400)) + fadeIn()`).
* **Back Transition:** Horizontal slide out to right (`slideOutOfContainer(SlideDirection.End, tween(400)) + fadeOut()`).

#### 3. `login` & `register`
* **Navigation Action:**
  * Login success $\rightarrow$ `navController.navigate("main") { popUpTo(0) { inclusive = true } }`
  * Register success $\rightarrow$ `navController.navigate("profile_setup")`

#### 4. `main` (Bottom Navigation Graph)
* **Hosts:** `HomeScreen`, `ModuleListScreen`, `LibraryScreen`, `ProgressScreen`, `SettingsScreen`.
* **Tab Switch Behavior:**
  ```kotlin
  navController.navigate(item.route) {
      popUpTo(navController.graph.findStartDestination().id) {
          saveState = true
      }
      launchSingleTop = true
      restoreState = true
  }
  ```

#### 5. `module/{moduleId}`
* **Argument:** `moduleId` (`String`, e.g. `rent-law`, `wage-law`).
* **Transition:** Horizontal slide transition (400ms duration).
* **Backstack Action:** Pop backstack returns to calling tab (`main/home` or `main/learn`).

#### 6. `scenario/{scenarioId}`
* **Argument:** `scenarioId` (`String`, e.g. `rent_1`, `posh_verbal_harassment`).
* **Transition:** Vertical slide up modal transition:
  * Enter: `slideIntoContainer(SlideDirection.Up, tween(450)) + fadeIn()`
  * Exit: `slideOutOfContainer(SlideDirection.Down, tween(450)) + fadeOut()`
* **Internal Next Scenario Jump:**
  ```kotlin
  navController.navigate("scenario/$targetScenarioId") {
      popUpTo("scenario/{scenarioId}") { inclusive = true }
  }
  ```
* **Return Action:** `navController.popBackStack("module/{moduleId}", inclusive = false)` safely returns user to the corresponding Law Detail screen.

---

## 4. Navigation Parameter & Contract Specifications

### `ScenarioNavigationContract`
* **File:** `ScenarioNavigationContract.kt`
* **Events (`ScenarioNavigationEvent`):**
  * `OpenSummary(scenarioId: String)`
  * `RetryScenario(scenarioId: String)`
  * `RestartScenario(scenarioId: String)`
  * `SaveSummary(scenarioId: String)`
  * `FinishScenario(scenarioId: String)`
  * `ReturnToLawDetail(categoryId: String)`
