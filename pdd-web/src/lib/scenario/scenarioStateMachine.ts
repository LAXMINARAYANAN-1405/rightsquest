import { Scenario, StateMachineState, ScenarioStage } from "./types";

/**
 * Pure, deterministic state machine for Scenario Engine transitions.
 * Does NOT contain Firestore, XP calculations, persistence, or UI logic.
 */
export class ScenarioStateMachine {
  /**
   * Create initial state machine state for a scenario
   */
  static createInitialState(
    scenarioId: string,
    initialStageId: string = "start"
  ): StateMachineState {
    return {
      scenarioId,
      currentStageId: initialStageId,
      selectedChoiceId: null,
      exploredChoiceIds: [],
      retryCount: 0,
      isCompleted: false,
      history: [initialStageId],
    };
  }

  /**
   * Select a choice option without navigating yet
   */
  static selectChoice(
    state: StateMachineState,
    choiceId: string
  ): StateMachineState {
    return {
      ...state,
      selectedChoiceId: choiceId,
    };
  }

  /**
   * Submit the currently selected choice and transition to target stage
   */
  static submitChoice(
    state: StateMachineState,
    scenario: Scenario
  ): StateMachineState {
    if (!state.selectedChoiceId) return state;

    const currentStage = this.getCurrentStage(state, scenario);
    if (!currentStage) return state;

    const selectedChoice = currentStage.choices.find(
      (c) => c.localChoiceId === state.selectedChoiceId
    );
    if (!selectedChoice) return state;

    const targetStageId = selectedChoice.nextStageId;
    const targetStage = scenario.stages.find((s) => s.localStageId === targetStageId);
    const isCompleted = state.isCompleted;

    return {
      ...state,
      currentStageId: targetStageId,
      isCompleted,
      history: [...state.history, targetStageId],
    };
  }

  /**
   * Execute retry transition from LOSS or WARNING outcome stage back to CONTEXT start stage
   */
  static retry(state: StateMachineState): StateMachineState {
    const explored = state.selectedChoiceId
      ? Array.from(new Set([...state.exploredChoiceIds, state.selectedChoiceId]))
      : state.exploredChoiceIds;

    return {
      ...state,
      currentStageId: "start",
      selectedChoiceId: null,
      exploredChoiceIds: explored,
      retryCount: state.retryCount + 1,
      history: [...state.history, "start"],
    };
  }

  /**
   * Direct transition to a specific stage ID (e.g. final_summary)
   */
  static transitionToStage(
    state: StateMachineState,
    targetStageId: string,
    scenario: Scenario
  ): StateMachineState {
    const targetStage = scenario.stages.find((s) => s.localStageId === targetStageId);
    if (!targetStage) return state;

    const isCompleted = state.isCompleted;

    return {
      ...state,
      currentStageId: targetStageId,
      selectedChoiceId: null,
      isCompleted,
      history: [...state.history, targetStageId],
    };
  }

  /**
   * Helper to get active stage object from state and scenario
   */
  static getCurrentStage(
    state: StateMachineState,
    scenario: Scenario
  ): ScenarioStage | null {
    return (
      scenario.stages.find((s) => s.localStageId === state.currentStageId) || null
    );
  }

  /**
   * Validate that scenario decision graph is connected and has valid stage IDs
   */
  static validateStateGraph(scenario: Scenario): { valid: boolean; errors: string[] } {
    const errors: string[] = [];
    const stageIds = new Set(scenario.stages.map((s) => s.localStageId));

    if (!stageIds.has("start")) {
      errors.push(`Scenario '${scenario.id}' is missing mandatory 'start' stage.`);
    }

    scenario.stages.forEach((stage) => {
      stage.choices.forEach((choice) => {
        if (!stageIds.has(choice.nextStageId)) {
          errors.push(
            `Stage '${stage.localStageId}' choice '${choice.localChoiceId}' references unknown nextStageId '${choice.nextStageId}'.`
          );
        }
      });
    });

    return {
      valid: errors.length === 0,
      errors,
    };
  }
}
