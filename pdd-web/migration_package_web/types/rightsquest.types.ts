/**
 * RightsQuest Web Migration Types
 * 
 * TypeScript definitions matching the seed JSON data schemas extracted
 * from the RightsQuest Android application.
 */

// ============================================================================
// LAW CATEGORIES
// ============================================================================

export interface Category {
  /** Unique category identifier (e.g. 'rent-law', 'wage-law', 'consumer-protection-act', 'posh-act') */
  id: string;
  /** English title of the law category */
  titleEn: string;
  /** Tamil title of the law category */
  titleTa: string;
  /** Short English description */
  descriptionEn: string;
  /** Short Tamil description */
  descriptionTa: string;
  /** Emoji icon representing the category (e.g. '🏠', '💼', '🛍️', '🛡️') */
  icon: string;
}

// ============================================================================
// SCENARIO METADATA & STAGES
// ============================================================================

export interface ScenarioMeta {
  /** Unique scenario identifier (e.g. 'rent_1', 'consumer_warranty_denied') */
  id: string;
  /** Associated law category ID */
  categoryId: string;
  /** English scenario title */
  titleEn: string;
  /** Tamil scenario title */
  titleTa: string;
}

/** Stage classification types within a scenario state machine */
export type ScenarioStageType = 'CONTEXT' | 'OUTCOME' | 'SUMMARY';

/** Classification of user decision outcome */
export type OutcomeType = 'SUCCESS' | 'LOSS' | 'WARNING';

export interface Choice {
  /** Local choice ID within the stage (e.g. 'c1', 'c2', 'c3', 'c_summary') */
  localChoiceId: string;
  /** English text displayed on the choice button */
  textEn: string;
  /** Tamil text displayed on the choice button */
  textTa: string;
  /** Target localStageId to transition to (e.g. 'outcome_success', 'final_summary') */
  nextStageId: string;
}

export interface Stage {
  /** Local stage ID within the scenario (e.g. 'start', 'outcome_success', 'final_summary') */
  localStageId: string;
  /** Stage type classification */
  type: ScenarioStageType;
  /** English title of the stage */
  titleEn: string;
  /** Tamil title of the stage */
  titleTa: string;
  /** Main narrative narrative text for the stage (English) */
  textEn: string;
  /** Main narrative narrative text for the stage (Tamil) */
  textTa: string;
  /** Outcome classification (null for CONTEXT and SUMMARY stages) */
  outcomeType: OutcomeType | null;
  /** Array of choice options leading to next stages */
  choices: Choice[];
}

// ============================================================================
// SCENARIO SUMMARY & RECAP
// ============================================================================

export interface ScenarioSummary {
  /** Scenario ID associated with this summary */
  scenarioId: string;
  /** Brief situation headline in English */
  situationEn: string;
  /** Brief situation headline in Tamil */
  situationTa: string;
  /** Statutory legal meaning/explanation citing relevant Acts & Sections (English) */
  meaningEn: string | null;
  /** Statutory legal meaning/explanation citing relevant Acts & Sections (Tamil) */
  meaningTa: string | null;
  /** Array of actionable step-by-step guidance strings (English) */
  actionsEn: string[];
  /** Array of actionable step-by-step guidance strings (Tamil) */
  actionsTa: string[];
  /** Array of required evidentiary documents to gather (English) */
  documentsEn: string[];
  /** Array of required evidentiary documents to gather (Tamil) */
  documentsTa: string[];
}

/** Complete scenario data container wrapping metadata, stage graph, and summary recap */
export interface ScenarioFull {
  scenario: ScenarioMeta;
  stages: Stage[];
  summary: ScenarioSummary;
}

// ============================================================================
// STANDALONE LEGAL FACTS
// ============================================================================

export interface LegalFact {
  /** Unique legal fact identifier (e.g. 'rent-1', 'posh-12') */
  id: string;
  /** Law category identifier */
  categoryId: string;
  /** Legal fact statement in English */
  textEn: string;
  /** Legal fact statement in Tamil */
  textTa: string;
  /** Citation or statutory source in English (e.g. 'Model Tenancy Act, Section 5') */
  sourceEn: string;
  /** Citation or statutory source in Tamil */
  sourceTa: string;
}

// ============================================================================
// USER STATE MACHINE & PROGRESS TYPES
// ============================================================================

export interface PlayerSessionState {
  /** Current active stage key (format: `${scenarioId}-${localStageId}`) */
  currentStageId: string;
  /** Currently highlighted/selected choice ID */
  selectedChoiceId: string | null;
  /** Set of choice IDs already picked during this session (disabled on retry) */
  exploredChoices: string[];
  /** Total number of retries executed during this scenario session */
  retryCount: number;
  /** Whether the scenario has reached a SUCCESS outcome */
  isCompleted: boolean;
  /** Whether the summary has been saved to the user's library */
  isSummarySaved: boolean;
}

export type LanguagePreference = 'en' | 'ta' | 'both';
