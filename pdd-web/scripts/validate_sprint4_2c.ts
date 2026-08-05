import { ContentLoader } from "../src/services/contentLoader";
import { scenarioRepository } from "../src/lib/scenario/scenarioRepository";
import { LAW_CATEGORIES } from "../src/data/seed/categories";
import { SCENARIOS_METADATA } from "../src/data/seed/scenarios";
import { LEGAL_FACTS } from "../src/data/seed/legalFacts";

function validateSprint42C() {
  console.log("=== STARTING SPRINT 4.2C VALIDATION ===");

  // 1. Categories Verification
  console.log(`LAW_CATEGORIES count: ${LAW_CATEGORIES.length}`);
  if (LAW_CATEGORIES.length !== 4) {
    throw new Error(`Expected 4 categories in LAW_CATEGORIES, got ${LAW_CATEGORIES.length}`);
  }
  const categoryIds = LAW_CATEGORIES.map((c) => c.id);
  console.log(`Loaded Category IDs: ${JSON.stringify(categoryIds)}`);

  const expectedCategories = ["rent-law", "wage-law", "consumer-protection-act", "posh-act"];
  expectedCategories.forEach((catId) => {
    if (!categoryIds.includes(catId)) {
      throw new Error(`Expected category '${catId}' not found in LAW_CATEGORIES`);
    }
  });
  console.log("✓ 4 Categories verified in Learn data source");

  // 2. Scenarios Verification & Category Grouping
  console.log(`SCENARIOS_METADATA count: ${SCENARIOS_METADATA.length}`);
  if (SCENARIOS_METADATA.length !== 20) {
    throw new Error(`Expected 20 scenarios in SCENARIOS_METADATA, got ${SCENARIOS_METADATA.length}`);
  }

  const scenariosPerCategory: Record<string, number> = {};
  SCENARIOS_METADATA.forEach((s) => {
    scenariosPerCategory[s.categoryId] = (scenariosPerCategory[s.categoryId] || 0) + 1;
  });

  console.log(`Scenarios count per category: ${JSON.stringify(scenariosPerCategory)}`);

  expectedCategories.forEach((catId) => {
    const count = scenariosPerCategory[catId] || 0;
    if (count !== 5) {
      throw new Error(`Expected 5 scenarios for category '${catId}', got ${count}`);
    }
    console.log(`✓ Category '${catId}' contains exactly 5 scenarios`);
  });

  // 3. Legal Facts Verification
  console.log(`LEGAL_FACTS count: ${LEGAL_FACTS.length}`);
  if (LEGAL_FACTS.length !== 104) {
    throw new Error(`Expected 104 legal facts in LEGAL_FACTS, got ${LEGAL_FACTS.length}`);
  }
  console.log("✓ 104 Legal Facts verified in Learn module data source");

  // 4. Scenario Launch Routing Verification
  SCENARIOS_METADATA.forEach((meta) => {
    const fullScenario = scenarioRepository.getScenarioById(meta.id);
    if (!fullScenario) {
      throw new Error(`Scenario '${meta.id}' listed in metadata could not be fetched from ScenarioRepository`);
    }
    if (fullScenario.stages.length === 0) {
      throw new Error(`Scenario '${meta.id}' has 0 stages for player execution`);
    }
  });
  console.log("✓ All 20 scenarios launchable via ScenarioRepository & ScenarioEngine");

  console.log("=== ALL SPRINT 4.2C INTEGRATION VALIDATIONS PASSED SUCCESSFULLY ===");
}

validateSprint42C();
