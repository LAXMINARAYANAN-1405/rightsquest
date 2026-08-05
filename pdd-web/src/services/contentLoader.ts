import { LawCategory } from "@/data/seed/categories";
import { LegalFact } from "@/data/seed/legalFacts";
import { Choice, Scenario, ScenarioFull, ScenarioStage } from "@/lib/scenario/types";

import categoriesData from "@/data/seed/categories.json";
import legalFactsData from "@/data/seed/legal_facts.json";
import rentScenarios from "@/data/seed/scenarios_rent.json";
import wageScenarios from "@/data/seed/scenarios_wage.json";
import consumerScenarios from "@/data/seed/scenarios_consumer.json";
import poshScenarios from "@/data/seed/scenarios_posh.json";

/**
 * Lightweight adapter mapping Android ScenarioFull JSON to Web Scenario model.
 */
export function mapScenarioFullToScenario(sf: ScenarioFull): Scenario {
  const stageIdMap: Record<string, string> = {};

  sf.stages.forEach((st) => {
    if (st.type === "CONTEXT") {
      stageIdMap[st.localStageId] = "start";
    } else if (st.type === "SUMMARY") {
      stageIdMap[st.localStageId] = "final_summary";
    } else if (st.type === "OUTCOME") {
      if (st.outcomeType === "SUCCESS") stageIdMap[st.localStageId] = "outcome_success";
      else if (st.outcomeType === "LOSS") stageIdMap[st.localStageId] = "outcome_loss";
      else if (st.outcomeType === "WARNING") stageIdMap[st.localStageId] = "outcome_warning";
    }
  });

  const stages: ScenarioStage[] = sf.stages.map((st) => {
    const normalizedLocalId = stageIdMap[st.localStageId] || st.localStageId;
    const choices: Choice[] = st.choices.map((c) => ({
      localChoiceId: c.localChoiceId,
      textEn: c.textEn,
      textTa: c.textTa,
      nextStageId: stageIdMap[c.nextStageId] || c.nextStageId,
    }));

    return {
      localStageId: normalizedLocalId,
      type: st.type,
      titleEn: st.titleEn,
      titleTa: st.titleTa,
      textEn: st.textEn,
      textTa: st.textTa,
      outcomeType: st.outcomeType,
      choices,
    };
  });

  return {
    id: sf.scenario.id,
    categoryId: sf.scenario.categoryId,
    titleEn: sf.scenario.titleEn,
    titleTa: sf.scenario.titleTa,
    stages,
    summary: sf.summary,
  };
}

const LEVEL_MAP: Record<string, string> = {
  "rent-law": "Beginner",
  "wage-law": "Beginner",
  "consumer-protection-act": "Intermediate",
  "posh-act": "Advanced",
};

/**
 * Pure ContentLoader service for loading JSON seed datasets.
 * Performs zero business logic.
 */
export class ContentLoader {
  private static cachedScenarios: Scenario[] | null = null;
  private static cachedRawScenarios: ScenarioFull[] | null = null;

  /**
   * Load all law categories
   */
  public static getCategories(): LawCategory[] {
    return (categoriesData as any[]).map((cat) => ({
      ...cat,
      level: cat.level || LEVEL_MAP[cat.id] || "Beginner",
    })) as LawCategory[];
  }

  /**
   * Load all raw unmapped scenario objects (20 scenarios)
   */
  public static getAllRawScenarios(): ScenarioFull[] {
    if (!this.cachedRawScenarios) {
      this.cachedRawScenarios = [
        ...(rentScenarios as unknown as ScenarioFull[]),
        ...(wageScenarios as unknown as ScenarioFull[]),
        ...(consumerScenarios as unknown as ScenarioFull[]),
        ...(poshScenarios as unknown as ScenarioFull[]),
      ];
    }
    return this.cachedRawScenarios;
  }

  /**
   * Load all scenarios mapped to Web Scenario domain interface (20 scenarios)
   */
  public static getAllScenarios(): Scenario[] {
    if (!this.cachedScenarios) {
      this.cachedScenarios = this.getAllRawScenarios().map((sf) =>
        mapScenarioFullToScenario(sf)
      );
    }
    return this.cachedScenarios;
  }

  /**
   * Load scenario by scenario ID
   */
  public static getScenarioById(id: string): Scenario | null {
    return this.getAllScenarios().find((s) => s.id === id) || null;
  }

  public static getScenariosByCategory(categoryId: string): Scenario[] {
    return this.getAllScenarios().filter((s) => s.categoryId === categoryId);
  }

  /**
   * Load all legal facts (104 legal facts)
   */
  public static getAllLegalFacts(): LegalFact[] {
    return legalFactsData as LegalFact[];
  }

  /**
   * Load legal facts by law category ID
   */
  public static getLegalFactsByCategory(categoryId: string): LegalFact[] {
    return this.getAllLegalFacts().filter((fact) => fact.categoryId === categoryId);
  }
}
