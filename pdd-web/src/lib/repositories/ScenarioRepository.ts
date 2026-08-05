import { ScenarioEngineState } from "../scenario/types";

const LOCAL_STORAGE_DRAFT_PREFIX = "rq_scenario_draft_";

/**
 * ScenarioRepository
 * Handles persistence for scenario session drafts in local storage cache (localStorage).
 * 
 * Compliant with Repository Coding Standard Version 1.0.
 */
export class ScenarioRepository {
  private static instance: ScenarioRepository;

  private constructor() {}

  public static getInstance(): ScenarioRepository {
    if (!ScenarioRepository.instance) {
      ScenarioRepository.instance = new ScenarioRepository();
    }
    return ScenarioRepository.instance;
  }

  /**
   * Get transient scenario draft state from local storage cache
   */
  getDraft(scenarioId: string): ScenarioEngineState | null {
    if (typeof window === "undefined" || !scenarioId) return null;
    const draftKey = `${LOCAL_STORAGE_DRAFT_PREFIX}${scenarioId}`;
    try {
      const stored = localStorage.getItem(draftKey);
      if (stored) {
        return JSON.parse(stored);
      }
    } catch (e) {
      console.error("[ScenarioRepository] Failed to restore scenario draft from localStorage", e);
    }
    return null;
  }

  /**
   * Save transient scenario draft state to local storage cache
   */
  saveDraft(scenarioId: string, state: ScenarioEngineState): void {
    if (typeof window === "undefined" || !scenarioId) return;
    const draftKey = `${LOCAL_STORAGE_DRAFT_PREFIX}${scenarioId}`;
    try {
      localStorage.setItem(draftKey, JSON.stringify(state));
    } catch (e) {
      console.error("[ScenarioRepository] Failed to save scenario draft to localStorage", e);
    }
  }

  /**
   * Clear transient scenario draft state from local storage cache
   */
  clearDraft(scenarioId: string): void {
    if (typeof window === "undefined" || !scenarioId) return;
    const draftKey = `${LOCAL_STORAGE_DRAFT_PREFIX}${scenarioId}`;
    try {
      localStorage.removeItem(draftKey);
    } catch (e) {
      console.error("[ScenarioRepository] Failed to clear scenario draft from localStorage", e);
    }
  }
}

export const scenarioRepository = ScenarioRepository.getInstance();
