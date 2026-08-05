import fs from "fs";
import path from "path";

// Load .env.local into process.env before importing Firebase-dependent modules
try {
  const envPath = path.resolve(__dirname, "../.env.local");
  if (fs.existsSync(envPath)) {
    const envConfig = fs.readFileSync(envPath, "utf8");
    envConfig.split("\n").forEach((line) => {
      const [key, ...valueParts] = line.trim().split("=");
      if (key && valueParts.length > 0) {
        process.env[key.trim()] = valueParts.join("=").trim();
      }
    });
  }
} catch (e) {
  // Fallback
}

// Mock browser environment for localStorage & window.navigator in Node CLI
if (typeof window === "undefined") {
  const memoryStorage = new Map<string, string>();
  (global as any).window = {
    navigator: { userAgent: "NodeTestRunner" },
  };

  (global as any).localStorage = {
    getItem: (key: string) => memoryStorage.get(key) || null,
    setItem: (key: string, value: string) => memoryStorage.set(key, value),
    removeItem: (key: string) => memoryStorage.delete(key),
    clear: () => memoryStorage.clear(),
  };
}

import { scenarioRepository } from "../src/lib/scenario/scenarioRepository";
import { ScenarioEngine } from "../src/lib/scenario/scenarioEngine";
import { progressService } from "../src/services/progressService";
import { userRepository } from "../src/lib/repositories/UserRepository";
import { syncQueueRepository } from "../src/lib/repositories/SyncQueueRepository";

async function validateSprint42B() {
  console.log("=== STARTING SPRINT 4.2B VALIDATION ===");

  // 1. Verify Repository Data Retrieval
  const allScenarios = scenarioRepository.getAllScenarios();
  console.log(`Repository returned ${allScenarios.length} scenarios.`);
  if (allScenarios.length !== 20) {
    throw new Error(`Expected 20 scenarios from ScenarioRepository, got ${allScenarios.length}`);
  }
  console.log("✓ getAllScenarios() returned 20 scenarios");

  const rentScenarios = scenarioRepository.getScenariosByCategory("rent-law");
  if (rentScenarios.length !== 5) {
    throw new Error(`Expected 5 rent-law scenarios, got ${rentScenarios.length}`);
  }
  console.log("✓ getScenariosByCategory('rent-law') returned 5 scenarios");

  const targetScenarioId = "consumer_warranty_denied";
  const scenario = scenarioRepository.getScenarioById(targetScenarioId);
  if (!scenario) {
    throw new Error(`Scenario '${targetScenarioId}' not found in repository`);
  }
  console.log(`✓ getScenarioById('${targetScenarioId}') loaded: "${scenario.titleEn}"`);

  // 2. Verify Initial Scenario Engine State
  let engineState = ScenarioEngine.initEngineState(scenario.id);
  console.log(`Initial Stage ID: ${engineState.currentStageId}`);

  const firstStage = scenario.stages[0];
  console.log(`Initial Stage Title: "${firstStage.titleEn}"`);

  // 3. Test Choice Selection & Navigation to OUTCOME Stage
  if (!firstStage.choices || firstStage.choices.length === 0) {
    throw new Error("Initial stage missing choices");
  }

  // Find success choice or target stage with outcomeType === 'SUCCESS'
  const successStage = scenario.stages.find((s) => s.outcomeType === "SUCCESS");
  const successChoice = firstStage.choices.find((c) => c.nextStageId === successStage?.localStageId) || firstStage.choices[0];

  console.log(`Selected choice '${successChoice.localChoiceId}' targeting '${successChoice.nextStageId}'`);

  engineState = ScenarioEngine.selectChoice(engineState, successChoice.localChoiceId);
  engineState = ScenarioEngine.submitChoice(engineState, scenario);

  console.log(`New Stage after choice submit: ${engineState.currentStageId}`);
  if (engineState.currentStageId !== successChoice.nextStageId) {
    throw new Error(`Expected currentStageId '${successChoice.nextStageId}', got '${engineState.currentStageId}'`);
  }
  console.log("✓ Choice navigation to OUTCOME stage succeeded");

  // 4. Test Transition to SUMMARY Stage
  const summaryStage = scenario.stages.find((s) => s.type === "SUMMARY") || scenario.stages[scenario.stages.length - 1];
  engineState = ScenarioEngine.transitionToStage(engineState, summaryStage.localStageId, scenario);

  console.log(`New Stage after transition to summary: ${engineState.currentStageId}`);
  if (engineState.currentStageId !== summaryStage.localStageId) {
    throw new Error(`Expected stage '${summaryStage.localStageId}', got '${engineState.currentStageId}'`);
  }
  console.log("✓ Transition to Summary stage succeeded");

  // 5. Test Complete Scenario Workflow & +100 XP Award & Persistence & Sync Queue
  const mockUserId = "test_user_sprint4_2b";

  // Save complete user profile in local cache
  userRepository.saveUserProfileLocal({
    userId: mockUserId,
    name: "Test User",
    email: "test@rightsquest.org",
    preferredLanguage: "en",
    joinedDate: Date.now(),
    totalXP: 0,
    currentStreak: 1,
    lastActiveDate: Date.now(),
  });

  engineState = await ScenarioEngine.completeScenarioWorkflow(engineState, scenario, mockUserId);

  console.log(`Scenario Completed: ${engineState.isCompleted}`);
  console.log(`Earned XP: ${engineState.earnedXp}`);
  if (!engineState.isCompleted) {
    throw new Error("Scenario isCompleted is false after completion workflow");
  }
  if (engineState.earnedXp < 100) {
    throw new Error(`Expected at least +100 XP awarded, got ${engineState.earnedXp}`);
  }
  console.log("✓ Scenario completion & +100 XP award verified");

  // Verify Completion Persistence via ProgressService
  const completedIds = progressService.getCompletedScenarioIds();
  console.log(`Completed scenario IDs in progressService: ${JSON.stringify(completedIds)}`);
  if (!completedIds.includes(scenario.id)) {
    throw new Error(`Scenario '${scenario.id}' not found in completed scenario IDs cache`);
  }
  console.log("✓ Scenario completion persistence verified");

  // Verify User Profile Local Cache XP Update
  const profile = userRepository.getProfileFromLocalCache();
  console.log(`User Profile Total XP: ${profile?.totalXP}`);
  if (!profile || profile.totalXP !== 100) {
    throw new Error(`Expected user profile totalXP = 100, got ${profile?.totalXP}`);
  }
  console.log("✓ User profile XP update (+100 XP) verified");

  // Verify Sync Queue Operation
  const syncQueue = syncQueueRepository.getQueue();
  console.log(`Sync Queue operations count: ${syncQueue.length}`);
  if (syncQueue.length === 0) {
    throw new Error("Sync queue is empty after scenario completion workflow");
  }
  console.log(`✓ Firestore sync operations queued (${syncQueue.length} operations)`);

  console.log("=== ALL SPRINT 4.2B INTEGRATION VALIDATIONS PASSED SUCCESSFULLY ===");
}

validateSprint42B().then(() => {
  process.exit(0);
}).catch((err) => {
  console.error("Sprint 4.2B Validation Failed:", err);
  process.exit(1);
});
