import { scenarioRepository } from "@/lib/scenario/scenarioRepository";

export interface ScenarioMetadata {
  id: string;
  categoryId: string;
  titleEn: string;
  titleTa: string;
  descriptionEn: string;
  descriptionTa: string;
  estimatedTime: string;
  xpReward: number;
  orderIndex: number;
}

/**
 * Builds ScenarioMetadata array from scenarioRepository audited content.
 */
export function buildScenariosMetadata(): ScenarioMetadata[] {
  const scenarios = scenarioRepository.getAllScenarios();
  const categoryCountMap: Record<string, number> = {};

  return scenarios.map((s) => {
    categoryCountMap[s.categoryId] = (categoryCountMap[s.categoryId] || 0) + 1;
    const firstStage = s.stages[0];

    return {
      id: s.id,
      categoryId: s.categoryId,
      titleEn: s.titleEn,
      titleTa: s.titleTa,
      descriptionEn: firstStage?.textEn || s.summary.situationEn,
      descriptionTa: firstStage?.textTa || s.summary.situationTa,
      estimatedTime: "3 mins",
      xpReward: 100,
      orderIndex: categoryCountMap[s.categoryId],
    };
  });
}

/**
 * SCENARIOS_METADATA sourced dynamically from ScenarioRepository
 */
export const SCENARIOS_METADATA: ScenarioMetadata[] = buildScenariosMetadata();
