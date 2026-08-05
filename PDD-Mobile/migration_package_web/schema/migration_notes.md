# Migration Notes & Behavioral Rules

This document details critical field names, localization conventions, game loop mechanics, retry behavior, and XP calculations to ensure 100% behavioral parity between the Android app and the RightsQuest Web application.

---

## 1. Important Field Names & Key Parity

When importing JSON data or writing TypeScript interfaces for Web, preserve these exact field names:

| Category / Domain | Exact Field Name | Type | Notes |
| :--- | :--- | :--- | :--- |
| **Category** | `categoryId` | `string` | Must match one of: `'rent-law'`, `'wage-law'`, `'consumer-protection-act'`, `'posh-act'`. |
| **Stage Local ID** | `localStageId` | `string` | Local stage key (`'start'`, `'outcome_success'`, `'outcome_loss'`, `'outcome_warning'`, `'final_summary'`). |
| **Choice Local ID** | `localChoiceId` | `string` | Local choice key (`'c1'`, `'c2'`, `'c3'`, `'c_summary'`). |
| **Choice Target** | `nextStageId` | `string` | Targets `localStageId` of another stage. |
| **Summary Actions** | `actionsEn`, `actionsTa` | `string[]` | Array of step-by-step action guidance strings. |
| **Summary Documents**| `documentsEn`, `documentsTa` | `string[]` | Array of required evidentiary document strings. |
| **Legal Meaning** | `meaningEn`, `meaningTa` | `string \| null` | Deep legal explanation with Act & Section citations. |

---

## 2. Bilingual Keys & Language Modes

RightsQuest supports **3 Language Modes**:
1. `'en'`: English only.
2. `'ta'`: Tamil only.
3. `'both'`: Bilingual stacked mode (Default).

### Stacked Rendering Rule (`'both'` Mode)
When language preference is set to `'both'`:
* Render English text above Tamil text vertically.
* Maintain identical font size and color for both language lines.
* Apply a `4px` (`4dp`) gap between the English and Tamil text blocks.

---

## 3. Outcome Types & Classification

Every choice in a `CONTEXT` stage leads to an `OUTCOME` stage classified into one of 3 outcome types:

| Outcome Type | Visual Banner | Meaning & Behavior |
| :--- | :--- | :--- |
| **`SUCCESS`** | Green Banner (`#2ECC71`) | Legally correct decision. Unlocks completion flow, awards **+100 XP**, and enables Continue button to `SUMMARY` stage (`final_summary`). |
| **`LOSS`** | Red Banner (`#E74C3C`) | Legal surrender / financial loss. Tapping Continue triggers `retry()`, returning state to `start` stage while logging wrong choice. |
| **`WARNING`** | Amber Banner (`#F39C12`) | Aggressive action / risk of retaliation. Tapping Continue triggers `retry()`, returning state to `start` stage while logging wrong choice. |

---

## 4. Scenario State Machine & Retry Behavior

The scenario engine operates as a state machine:

```
[ CONTEXT Stage ('start') ]
           │
     Select & Submit Choice
           │
           ▼
[ OUTCOME Stage ]
   ├── SUCCESS  ──> Tapping Continue ──> [ SUMMARY Stage ('final_summary') ]
   │                                                 │
   │                                            Save Summary (+20 XP)
   │                                                 │
   │                                            Complete (+100 XP)
   │
   └── LOSS / WARNING ──> Tapping Continue ──> Executes retry()
                                                 │
                                                 ├── Increment retryCount (+1)
                                                 ├── Reset currentStageId to 'start'
                                                 └── Add choice to exploredChoices
```

### Explored Choice Freezing Rule
* When a user picks a choice leading to `LOSS` or `WARNING` and triggers `retry()`, record `localChoiceId` into an `exploredChoices` set.
* On returning to the `start` stage, choices present in `exploredChoices` should be displayed as **disabled** (or visually marked as previously tried) to guide the user toward the correct option.

---

## 5. Summary Structure & Bookmarking

Reaching the `SUMMARY` stage displays:
1. **Situation Headline** (`situationEn`/`situationTa`)
2. **Statutory Legal Meaning** (`meaningEn`/`meaningTa`)
3. **5 Key Action Steps** (`actionsEn`/`actionsTa`)
4. **5 Required Documents** (`documentsEn`/`documentsTa`)

### Bookmarking Action
* Tapping **"Save to Library"** stores the summary in Firestore `/users/{uid}/saved_summaries`.
* Grants **+20 XP** once per scenario summary bookmark.

---

## 6. Experience Points (XP) & Gamification Rules

| Event | XP Awarded | Firestore Sync Target |
| :--- | :---: | :--- |
| **Scenario Completion (`SUCCESS`)** | **+100 XP** | Increment `totalXP` in `/users/{uid}` + insert `/users/{uid}/completed_scenarios/{scenarioId}` |
| **Summary Bookmarked** | **+20 XP** | Increment `totalXP` in `/users/{uid}` + insert `/users/{uid}/saved_summaries/{summaryId}` |

### Legal Rank Formula
User rank tier is calculated based on total scenarios completed out of 20:
* **Percentage:** `(completedScenariosCount / 20) * 100`
* **Ranks:**
  1. *Novice Scholar* (0 - 19%)
  2. *Rights Explorer* (20 - 39%)
  3. *Legal Advocate* (40 - 59%)
  4. *Justice Champion* (60 - 79%)
  5. *Rights Master* (80 - 100%)
