import { ContentLoader } from "../src/services/contentLoader";

function validateSprint42A() {
  console.log("=== STARTING SPRINT 4.2A VALIDATION ===");

  // 1. Categories Validation
  const categories = ContentLoader.getCategories();
  console.log(`Categories count: ${categories.length}`);
  if (categories.length !== 4) {
    throw new Error(`Expected 4 categories, found ${categories.length}`);
  }
  categories.forEach((cat) => {
    if (!cat.id || !cat.titleEn || !cat.titleTa || !cat.descriptionEn || !cat.descriptionTa || !cat.icon) {
      throw new Error(`Invalid category structure: ${JSON.stringify(cat)}`);
    }
  });
  console.log("✓ Categories validation PASSED (4 categories loaded)");

  // 2. Scenarios Validation
  const scenarios = ContentLoader.getAllScenarios();
  console.log(`Scenarios count: ${scenarios.length}`);
  if (scenarios.length !== 20) {
    throw new Error(`Expected 20 scenarios, found ${scenarios.length}`);
  }

  const categoryCounts: Record<string, number> = {};

  scenarios.forEach((sc) => {
    // Metadata check
    if (!sc.id || !sc.categoryId || !sc.titleEn || !sc.titleTa) {
      throw new Error(`Scenario missing metadata: ${sc.id}`);
    }

    categoryCounts[sc.categoryId] = (categoryCounts[sc.categoryId] || 0) + 1;

    // Stages check
    if (!Array.isArray(sc.stages) || sc.stages.length === 0) {
      throw new Error(`Scenario ${sc.id} has no stages`);
    }

    sc.stages.forEach((st) => {
      if (!st.localStageId || !st.type || !st.titleEn || !st.titleTa || !st.textEn || !st.textTa) {
        throw new Error(`Stage missing required fields in ${sc.id} / ${st.localStageId}`);
      }

      if (!Array.isArray(st.choices)) {
        throw new Error(`Stage choices is not an array in ${sc.id} / ${st.localStageId}`);
      }

      st.choices.forEach((c) => {
        if (!c.localChoiceId || !c.textEn || !c.textTa || !c.nextStageId) {
          throw new Error(`Choice missing fields in ${sc.id} / ${st.localStageId} / ${c.localChoiceId}`);
        }
      });
    });

    // Summary check
    if (!sc.summary) {
      throw new Error(`Scenario ${sc.id} missing summary`);
    }
    const sum = sc.summary;
    if (
      !sum.scenarioId ||
      !sum.situationEn ||
      !sum.situationTa ||
      !Array.isArray(sum.actionsEn) ||
      sum.actionsEn.length === 0 ||
      !Array.isArray(sum.actionsTa) ||
      sum.actionsTa.length === 0 ||
      !Array.isArray(sum.documentsEn) ||
      sum.documentsEn.length === 0 ||
      !Array.isArray(sum.documentsTa) ||
      sum.documentsTa.length === 0
    ) {
      throw new Error(`Summary missing fields in ${sc.id}`);
    }
  });

  console.log(`Scenarios by category: ${JSON.stringify(categoryCounts)}`);
  console.log("✓ Scenarios validation PASSED (20 scenarios fully validated)");

  // 3. Legal Facts Validation
  const legalFacts = ContentLoader.getAllLegalFacts();
  console.log(`Legal Facts count: ${legalFacts.length}`);
  if (legalFacts.length !== 104) {
    throw new Error(`Expected 104 legal facts, found ${legalFacts.length}`);
  }

  legalFacts.forEach((fact) => {
    if (!fact.id || !fact.categoryId || !fact.textEn || !fact.textTa || !fact.sourceEn || !fact.sourceTa) {
      throw new Error(`Legal fact missing required fields: ${JSON.stringify(fact)}`);
    }
  });
  console.log("✓ Legal Facts validation PASSED (104 legal facts loaded)");

  console.log("=== ALL SPRINT 4.2A VALIDATIONS PASSED SUCCESSFULLY ===");
}

validateSprint42A();
