/**
 * RightsQuest Web Content Loader (Example Implementation)
 * 
 * Demonstrates how a Web Application (React, Next.js, Node) can import,
 * parse, and query the migrated JSON content without any Android dependencies.
 */

import {
  Category,
  LegalFact,
  ScenarioFull,
  ScenarioMeta,
  PlayerSessionState,
  Stage,
  Choice
} from '../types/rightsquest.types';

// Importing JSON datasets directly (bundled by Webpack / Vite / Next.js)
import categoriesData from '../data/categories.json';
import legalFactsData from '../data/legal_facts.json';
import rentScenarios from '../data/scenarios_rent.json';
import wageScenarios from '../data/scenarios_wage.json';
import consumerScenarios from '../data/scenarios_consumer.json';
import poshScenarios from '../data/scenarios_posh.json';

/**
 * In-memory registry of all imported scenario files
 */
const ALL_SCENARIOS: ScenarioFull[] = [
  ...(rentScenarios as ScenarioFull[]),
  ...(wageScenarios as ScenarioFull[]),
  ...(consumerScenarios as ScenarioFull[]),
  ...(poshScenarios as ScenarioFull[])
];

export class RightsQuestContentLoader {
  /**
   * Fetch all law categories
   */
  public static getCategories(): Category[] {
    return categoriesData as Category[];
  }

  /**
   * Fetch category by ID
   */
  public static getCategoryById(categoryId: string): Category | undefined {
    return this.getCategories().find((c) => c.id === categoryId);
  }

  /**
   * Fetch all scenarios across all categories
   */
  public static getAllScenarios(): ScenarioFull[] {
    return ALL_SCENARIOS;
  }

  /**
   * Fetch all scenarios for a specific law category
   */
  public static getScenariosByCategory(categoryId: string): ScenarioFull[] {
    return ALL_SCENARIOS.filter((s) => s.scenario.categoryId === categoryId);
  }

  /**
   * Find a specific scenario by scenarioId
   */
  public static getScenarioById(scenarioId: string): ScenarioFull | undefined {
    return ALL_SCENARIOS.find((s) => s.scenario.id === scenarioId);
  }

  /**
   * Fetch all legal facts
   */
  public static getAllLegalFacts(): LegalFact[] {
    return legalFactsData as LegalFact[];
  }

  /**
   * Fetch legal facts for a specific category
   */
  public static getLegalFactsByCategory(categoryId: string): LegalFact[] {
    return this.getAllLegalFacts().filter((fact) => fact.categoryId === categoryId);
  }

  /**
   * Get a random daily legal fact for the home dashboard
   */
  public static getRandomDailyFact(): LegalFact {
    const facts = this.getAllLegalFacts();
    const randomIndex = Math.floor(Math.random() * facts.length);
    return facts[randomIndex];
  }
}

/**
 * Example State Machine Engine for Web Scenario Player
 * Mirrors the logic from Android's ScenarioPlayerViewModel.kt
 */
export class ScenarioPlayerEngine {
  private scenario: ScenarioFull;
  private state: PlayerSessionState;

  constructor(scenario: ScenarioFull) {
    this.scenario = scenario;
    const startStage = scenario.stages.find((s) => s.localStageId === 'start') || scenario.stages[0];

    this.state = {
      currentStageId: startStage.localStageId,
      selectedChoiceId: null,
      exploredChoices: [],
      retryCount: 0,
      isCompleted: false,
      isSummarySaved: false,
    };
  }

  /** Get current player state */
  public getState(): PlayerSessionState {
    return { ...this.state };
  }

  /** Get current active stage object */
  public getCurrentStage(): Stage | undefined {
    return this.scenario.stages.find((s) => s.localStageId === this.state.currentStageId);
  }

  /** Select a choice in current stage */
  public selectChoice(choiceId: string): void {
    if (this.state.isCompleted) return;
    this.state.selectedChoiceId = choiceId;
  }

  /** Submit selected choice and execute state transition */
  public submitChoice(): { nextStage: Stage | undefined; outcome: string | null } {
    const currentStage = this.getCurrentStage();
    if (!currentStage || !this.state.selectedChoiceId) {
      return { nextStage: undefined, outcome: null };
    }

    const choice = currentStage.choices.find((c) => c.localChoiceId === this.state.selectedChoiceId);
    if (!choice) return { nextStage: undefined, outcome: null };

    // Record explored choice to prevent repeating on retry
    if (!this.state.exploredChoices.includes(choice.localChoiceId)) {
      this.state.exploredChoices.push(choice.localChoiceId);
    }

    const targetLocalId = choice.nextStageId;
    const targetStage = this.scenario.stages.find((s) => s.localStageId === targetLocalId);

    if (targetStage) {
      this.state.currentStageId = targetStage.localStageId;
      this.state.selectedChoiceId = null;

      if (targetStage.outcomeType === 'SUCCESS') {
        this.state.isCompleted = true;
      }
    }

    return {
      nextStage: targetStage,
      outcome: targetStage?.outcomeType || null,
    };
  }

  /** Reset stage back to start after a LOSS or WARNING outcome (Retry loop) */
  public retry(): void {
    const startStage = this.scenario.stages.find((s) => s.localStageId === 'start') || this.scenario.stages[0];
    this.state.currentStageId = startStage.localStageId;
    this.state.selectedChoiceId = null;
    this.state.retryCount += 1;
  }

  /** Mark summary as saved in user library */
  public markSummarySaved(): void {
    this.state.isSummarySaved = true;
  }
}
