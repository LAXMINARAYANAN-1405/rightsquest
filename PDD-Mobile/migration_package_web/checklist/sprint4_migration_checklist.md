# Sprint 4 Web Migration Checklist

Use this step-by-step checklist when executing the Sprint 4 content migration into the `PDD-Web` project.

---

## Phase 1: Package Copy & Placement

- [ ] **Step 1.1:** Copy the `migration_package_web/data/` folder into `PDD-Web/src/data/seed/`.
- [ ] **Step 1.2:** Copy `migration_package_web/types/rightsquest.types.ts` into `PDD-Web/src/types/rightsquest.types.ts`.
- [ ] **Step 1.3:** Verify all 6 JSON files (`categories.json`, `legal_facts.json`, `scenarios_rent.json`, `scenarios_wage.json`, `scenarios_consumer.json`, `scenarios_posh.json`) are present in `PDD-Web`.

---

## Phase 2: Type Interfaces & Content Loader

- [ ] **Step 2.1:** Import `rightsquest.types.ts` into Web component modules.
- [ ] **Step 2.2:** Implement `ContentLoader` service in `PDD-Web/src/services/contentLoader.ts` using `content-loader.example.ts` as reference.
- [ ] **Step 2.3:** Run unit test / console check verifying that `getAllScenarios()` returns **20 scenarios**.
- [ ] **Step 2.4:** Run unit test / console check verifying that `getAllLegalFacts()` returns **104 legal facts**.

---

## Phase 3: Scenario State Machine Hook (`useScenarioPlayer`)

- [ ] **Step 3.1:** Create `useScenarioPlayer` React hook or Zustand store based on `ScenarioPlayerEngine`.
- [ ] **Step 3.2:** Verify state transition from `CONTEXT` stage (`start`) to `OUTCOME` stage (`outcome_success`, `outcome_loss`, `outcome_warning`).
- [ ] **Step 3.3:** Verify `retry()` execution on `LOSS` or `WARNING` outcome (resets stage to `start`, increments `retryCount`, disables explored choices).
- [ ] **Step 3.4:** Verify transition from `SUCCESS` outcome to `SUMMARY` stage (`final_summary`).

---

## Phase 4: UI Components & Rendering

- [ ] **Step 4.1:** Wire Category Overview screen to display 4 categories from `categories.json` with emojis (🏠, 💼, 🛍️, 🛡️).
- [ ] **Step 4.2:** Implement `<BilingualText />` component for vertical stacked rendering (`En` + `Ta`) when language mode is `'both'`.
- [ ] **Step 4.3:** Build Summary Modal / Page displaying Situation, Legal Meaning, 5 Action Steps, and 5 Required Documents.
- [ ] **Step 4.4:** Connect Legal Fact component on dashboard to display random item from `legal_facts.json`.

---

## Phase 5: Firestore Progress & Gamification Sync

- [ ] **Step 5.1:** Wire scenario completion to Firestore `/users/{uid}/completed_scenarios/{scenarioId}` (insert `completedAt`, `exploredChoicesCount`, `retryCount`).
- [ ] **Step 5.2:** Add **+100 XP** to user's `totalXP` in Firestore `/users/{uid}` upon scenario completion.
- [ ] **Step 5.3:** Wire summary bookmarking to Firestore `/users/{uid}/saved_summaries/{summaryId}` and add **+20 XP**.
- [ ] **Step 5.4:** Verify streak counter and Legal Rank percentage calculation `(completedCount / 20) * 100`.

---

## Phase 6: Final Quality Audit

- [ ] **Step 6.1:** Test all 5 scenarios under `rent-law`.
- [ ] **Step 6.2:** Test all 5 scenarios under `wage-law`.
- [ ] **Step 6.3:** Test all 5 scenarios under `consumer-protection-act`.
- [ ] **Step 6.4:** Test all 5 scenarios under `posh-act`.
- [ ] **Step 6.5:** Confirm zero missing strings, zero broken branch links, and complete Tamil text rendering.
