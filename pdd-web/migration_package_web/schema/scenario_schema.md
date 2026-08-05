# Scenario JSON Schema Specification

This document provides a comprehensive field-by-field breakdown of the JSON schema used across all RightsQuest scenario seed files (`scenarios_rent.json`, `scenarios_wage.json`, `scenarios_consumer.json`, `scenarios_posh.json`).

---

## 1. Top-Level Container (`ScenarioFull`)

Each scenario JSON file contains an array of scenario objects. Every object in the array represents a single scenario and adheres to the following root container structure:

```json
{
  "scenario": { ... },
  "stages": [ ... ],
  "summary": { ... }
}
```

| Field Name | Type | Required | Description |
| :--- | :--- | :---: | :--- |
| `scenario` | `Object` (`ScenarioMeta`) | Yes | Metadata header identifying the scenario and category. |
| `stages` | `Array<Stage>` | Yes | Directed graph of scenario flow stages (`CONTEXT`, `OUTCOME`, `SUMMARY`). |
| `summary` | `Object` (`ScenarioSummary`) | Yes | Educational recap, statutory citation, action steps, and document checklist. |

---

## 2. `scenario` Object (Metadata)

Defines basic identity information for the scenario.

```json
"scenario": {
  "id": "consumer_warranty_denied",
  "categoryId": "consumer-protection-act",
  "titleEn": "Warranty Claim Denied",
  "titleTa": "உத்தரவாதக் கோரிக்கை மறுப்பு"
}
```

| Field Name | Type | Required | Description |
| :--- | :--- | :---: | :--- |
| `id` | `String` | Yes | Unique string identifier across all categories (e.g. `rent_1`, `wage_unpaid_salary`, `consumer_warranty_denied`). |
| `categoryId` | `String` | Yes | Identifier matching one of the 4 categories (`rent-law`, `wage-law`, `consumer-protection-act`, `posh-act`). |
| `titleEn` | `String` | Yes | Scenario title in English. |
| `titleTa` | `String` | Yes | Scenario title in Tamil script. |

---

## 3. `stages` Array (State Graph)

Array of stage objects defining the scenario narrative, decision points, outcomes, and final recap.

```json
"stages": [
  {
    "localStageId": "start",
    "type": "CONTEXT",
    "titleEn": "Situation",
    "titleTa": "நிலைமை",
    "textEn": "You bought a Samsung 43-inch LED TV...",
    "textTa": "சென்னையில் உள்ள எலக்ட்ரானிக்ஸ் வேர்ல்ட் கடையில்...",
    "outcomeType": null,
    "choices": [ ... ]
  }
]
```

### Stage Attributes
| Field Name | Type | Nullable | Description |
| :--- | :--- | :---: | :--- |
| `localStageId` | `String` | No | Local stage identifier within the scenario (`start`, `outcome_loss`, `outcome_success`, `outcome_warning`, `final_summary`). |
| `type` | `Enum String` | No | Stage classification: `'CONTEXT'`, `'OUTCOME'`, or `'SUMMARY'`. |
| `titleEn` | `String` | No | Stage heading in English. |
| `titleTa` | `String` | No | Stage heading in Tamil script. |
| `textEn` | `String` | No | Detailed narrative text / explanation in English. |
| `textTa` | `String` | No | Detailed narrative text / explanation in Tamil. |
| `outcomeType` | `Enum String` | Yes | `null` for `CONTEXT` and `SUMMARY` stages. For `OUTCOME` stages: `'SUCCESS'`, `'LOSS'`, or `'WARNING'`. |
| `choices` | `Array<Choice>`| No | List of choices available in this stage (empty array for `SUMMARY` stages). |

---

## 4. `choices` Array (Branching Transitions)

Each stage contains an array of `choices` that drive state transitions.

```json
"choices": [
  {
    "localChoiceId": "c1",
    "textEn": "Accept the diagnosis and pay ₹12,000 to get it fixed quickly",
    "textTa": "அவர் கூறியதை ஏற்றுக்கொண்டு, விரைவாகச் சரிசெய்ய ₹12,000 செலுத்துங்கள்",
    "nextStageId": "outcome_loss"
  }
]
```

| Field Name | Type | Required | Description |
| :--- | :--- | :---: | :--- |
| `localChoiceId` | `String` | Yes | Local identifier for the choice option (`c1`, `c2`, `c3`, `c_summary`). |
| `textEn` | `String` | Yes | Choice option text displayed on button in English. |
| `textTa` | `String` | Yes | Choice option text displayed on button in Tamil. |
| `nextStageId` | `String` | Yes | Target `localStageId` that the player transitions to when this choice is submitted. |

---

## 5. `summary` Object (Recap & Resources)

Provides structured learning recaps, statutory citations, step-by-step action plans, and required document checklists.

```json
"summary": {
  "scenarioId": "consumer_warranty_denied",
  "situationEn": "Warranty Claim Denied & Unfair Trade Practice",
  "situationTa": "உத்தரவாதக் கோரிக்கை மறுப்பு & நியாயமற்ற வர்த்தக முறை",
  "meaningEn": "Under the Consumer Protection Act (CPA) 2019, an Express Warranty (Section 2(42)) is legally binding...",
  "meaningTa": "நுகர்வோர் பாதுகாப்பு சட்டம் 2019-ன் கீழ், வெளிப்படையான உத்தரவாதம் (பிரிவு 2(42)) சட்டப்பூர்வமாகக் கட்டுப்படுத்தக்கூடியது...",
  "actionsEn": [
    "Verify express warranty terms at the time of purchase and preserve the warranty card and bill.",
    "If a claim is denied verbally, demand a written inspection report..."
  ],
  "actionsTa": [
    "பொருளை வாங்கும் போது உத்தரவாத நிபந்தனைகளைச் சரிபார்த்து..."
  ],
  "documentsEn": [
    "Original purchase invoice/bill with clear date and merchant TIN/GST details.",
    "Manufacturer warranty card with official dealer stamp."
  ],
  "documentsTa": [
    "அசல் கொள்முதல் விலைப்பட்டியல் / பில்..."
  ]
}
```

| Field Name | Type | Nullable | Description |
| :--- | :--- | :---: | :--- |
| `scenarioId` | `String` | No | Scenario ID linked to this summary. |
| `situationEn` | `String` | No | Concise summary headline in English. |
| `situationTa` | `String` | No | Concise summary headline in Tamil. |
| `meaningEn` | `String` | Yes | Statutory legal explanation with specific Act & Section citations in English (or `null` for basic recaps). |
| `meaningTa` | `String` | Yes | Statutory legal explanation in Tamil (or `null`). |
| `actionsEn` | `Array<String>` | No | Array of 4 to 5 step-by-step practical action steps in English. |
| `actionsTa` | `Array<String>` | No | Array of 4 to 5 step-by-step practical action steps in Tamil. |
| `documentsEn` | `Array<String>` | No | Array of 3 to 5 evidentiary documents required for legal proceedings in English. |
| `documentsTa` | `Array<String>` | No | Array of 3 to 5 evidentiary documents required in Tamil. |

---

## 6. `legal_facts.json` Schema (Standalone Library Facts)

Standalone legal facts stored in `legal_facts.json`.

```json
{
  "id": "rent-1",
  "categoryId": "rent-law",
  "textEn": "Under Rent Control Acts, a tenant cannot be arbitrarily evicted by the landlord...",
  "textTa": "வாடகை ஒப்பந்த காலத்தின் போது, ஒப்பந்த மீறல்...",
  "sourceEn": "Rent Control Act",
  "sourceTa": "வாடகை கட்டுப்பாட்டு சட்டம்"
}
```

| Field Name | Type | Required | Description |
| :--- | :--- | :---: | :--- |
| `id` | `String` | Yes | Unique fact ID (`rent-1`, `wage-4`, `posh-10`). |
| `categoryId` | `String` | Yes | Category ID matching one of the 4 law categories. |
| `textEn` | `String` | Yes | Legal rule or statement in English. |
| `textTa` | `String` | Yes | Legal rule or statement in Tamil. |
| `sourceEn` | `String` | Yes | Statutory source or Act section in English (e.g. `Model Tenancy Act, Section 5`). |
| `sourceTa` | `String` | Yes | Statutory source or Act section in Tamil. |
