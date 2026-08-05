import { Scenario } from "./types";
import { ContentLoader } from "@/services/contentLoader";

/**
 * ScenarioRepository
 * Sourced directly from audited Android content via ContentLoader.
 * Preserves public API compatibility for all existing Web consumers.
 */
class ScenarioRepository {
  /**
   * Fetch a scenario by ID
   */
  getScenarioById(id: string): Scenario | null {
    return ContentLoader.getScenarioById(id);
  }

  /**
   * Fetch all scenarios for a specific law category ID
   */
  getScenariosByCategory(categoryId: string): Scenario[] {
    return ContentLoader.getScenariosByCategory(categoryId);
  }

  /**
   * Fetch all 20 scenarios
   */
  getAllScenarios(): Scenario[] {
    return ContentLoader.getAllScenarios();
  }
}

export const scenarioRepository = new ScenarioRepository();
