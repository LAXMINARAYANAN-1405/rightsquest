# RightsQuest — Web Content Migration Package (Sprint 4.1)

This self-contained package contains all seed datasets, TypeScript definitions, state machine examples, schema specifications, and checklists required to migrate the Android application's mature scenario content to the **RightsQuest Web** application.

---

## Package Overview & Folder Structure

```
migration_package_web/
├── data/                             # Pure Seed Datasets (Direct Copies)
│   ├── categories.json               # 4 Law Categories (Rent, Wage, Consumer, POSH)
│   ├── legal_facts.json              # 104 Standalone Legal Facts with Statutory Citations
│   ├── scenarios_rent.json           # 5 Rent & Tenancy Law Scenarios
│   ├── scenarios_wage.json           # 5 Wage & Salary Law Scenarios
│   ├── scenarios_consumer.json       # 5 Consumer Protection Act Scenarios
│   └── scenarios_posh.json           # 5 POSH Act Scenarios
│
├── schema/                           # Comprehensive Specifications
│   ├── scenario_schema.md            # Field-by-field JSON breakdown
│   ├── data_model.md                 # Room SQLite vs Web JSON/Firestore comparison
│   └── migration_notes.md            # Field names, outcome types, retry & XP rules
│
├── types/                            # Reference Type Definitions
│   └── rightsquest.types.ts          # TypeScript interfaces for scenarios, facts & state
│
├── services/                         # Example Web Integration Code
│   └── content-loader.example.ts     # Example TypeScript loader & scenario engine
│
├── checklist/                        # Execution Plan
│   └── sprint4_migration_checklist.md# Step-by-step migration checklist for PDD-Web
│
└── README.md                         # Package Overview & Instructions
```

---

## Migration Execution Sequence

To import this package into the `PDD-Web` project:

1. **Copy Seed Data:** Copy all `.json` files from `data/` into `PDD-Web/src/data/seed/`.
2. **Copy Types:** Copy `types/rightsquest.types.ts` into `PDD-Web/src/types/`.
3. **Implement Content Loader:** Refer to `services/content-loader.example.ts` to implement data querying in Web.
4. **Build Player Hook:** Port the state machine logic in `ScenarioPlayerEngine` to a React hook (`useScenarioPlayer`).
5. **Follow Checklist:** Execute tasks listed in `checklist/sprint4_migration_checklist.md`.

---

## Key Inventory Metrics

* **Scenarios:** **20 complete scenarios** (5 per category).
* **Law Categories:** **4 categories** (`rent-law`, `wage-law`, `consumer-protection-act`, `posh-act`).
* **Legal Facts:** **104 standalone facts** with statutory sources.
* **Localization:** **100% complete bilingual coverage** in English (`En`) and Tamil (`Ta`).
* **Summaries:** **20 recaps** featuring Situation, Statutory Legal Meaning, 5 Action Steps, and 5 Required Documents.

---

## Important Precautions & Safeguards

1. **Do NOT Modify Seed Files:** The JSON files in `data/` must be imported as-is. They represent audited, legally accurate content.
2. **Preserve Field Names:** Ensure property names (`actionsEn`, `documentsEn`, `meaningEn`, `nextStageId`, `localStageId`) match exact casing.
3. **Handle Stacked Bilingual Mode:** When user language preference is set to `'both'`, render English above Tamil vertically with a `4px` gap.
4. **Retry & Explored Choices:** When a user hits a `LOSS` or `WARNING` outcome and retries, remember to record picked choices in `exploredChoices` and render them disabled on the `start` stage.
5. **Firestore Parity:** Ensure Firestore progress sync path uses `/users/{uid}/completed_scenarios/{scenarioId}` and `/users/{uid}/saved_summaries/{summaryId}` to maintain cross-platform compatibility.
