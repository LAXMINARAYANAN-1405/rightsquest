export type StageType = "CONTEXT" | "OUTCOME" | "SUMMARY";
export type OutcomeType = "SUCCESS" | "LOSS" | "WARNING";

export interface Choice {
  localChoiceId: string; // e.g. "c1", "c2", "c3"
  textEn: string;
  textTa: string;
  nextStageId: string; // Target localStageId
}

export interface ScenarioStage {
  localStageId: string; // e.g. "start", "outcome_success", "final_summary"
  type: StageType;
  titleEn: string;
  titleTa: string;
  textEn: string;
  textTa: string;
  outcomeType?: OutcomeType | null;
  choices: Choice[];
}

export interface SummaryData {
  scenarioId: string;
  situationEn: string;
  situationTa: string;
  meaningEn?: string | null;
  meaningTa?: string | null;
  actionsEn: string[];
  actionsTa: string[];
  documentsEn: string[];
  documentsTa: string[];
}

export interface Scenario {
  id: string; // e.g. "rent_1"
  categoryId: string; // e.g. "rent-law"
  titleEn: string;
  titleTa: string;
  stages: ScenarioStage[];
  summary: SummaryData;
}

export interface ScenarioMeta {
  id: string;
  categoryId: string;
  titleEn: string;
  titleTa: string;
}

export interface ScenarioFull {
  scenario: ScenarioMeta;
  stages: ScenarioStage[];
  summary: SummaryData;
}

// Pure State Machine State (Deterministic)
export interface StateMachineState {
  scenarioId: string;
  currentStageId: string;
  selectedChoiceId: string | null;
  exploredChoiceIds: string[]; // Track choices selected during failed retries
  retryCount: number;
  isCompleted: boolean;
  history: string[]; // List of stage IDs visited
}

// Engine Orchestration State (Persisted session draft)
export interface ScenarioEngineState extends StateMachineState {
  isBookmarked: boolean;
  earnedXp: number;
  lastUpdated: number;
}
