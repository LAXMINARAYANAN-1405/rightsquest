import { Scenario, ScenarioEngineState } from "./types";
import { ScenarioStateMachine } from "./scenarioStateMachine";
import { progressService } from "@/services/progressService";
import { BookmarkService } from "../bookmarks/bookmarkService";
import { XpCalculator } from "../progress/xpCalculator";
import { AchievementEvaluator } from "../achievements/achievementEvaluator";
import { StreakCalculator } from "../progress/streakCalculator";
import { scenarioRepository } from "../repositories/ScenarioRepository";
import { userRepository } from "../repositories/UserRepository";
import { achievementRepository } from "../repositories/AchievementRepository";
import { syncManager } from "../sync/SyncManager";

export class ScenarioEngine {
  /**
   * Initialize or resume an engine state from ScenarioRepository draft
   */
  static initEngineState(scenarioId: string): ScenarioEngineState {
    const storedDraft = scenarioRepository.getDraft(scenarioId);
    if (storedDraft) {
      return storedDraft;
    }

    const initialStateMachine = ScenarioStateMachine.createInitialState(scenarioId);
    const isBookmarked = BookmarkService.isSummaryBookmarked(scenarioId);

    return {
      ...initialStateMachine,
      isBookmarked,
      earnedXp: 0,
      lastUpdated: Date.now(),
    };
  }

  /**
   * Save session draft via ScenarioRepository for browser refresh recovery
   */
  static saveDraft(state: ScenarioEngineState): void {
    scenarioRepository.saveDraft(state.scenarioId, state);
  }

  /**
   * Clear session draft via ScenarioRepository on completion or exit
   */
  static clearDraft(scenarioId: string): void {
    scenarioRepository.clearDraft(scenarioId);
  }

  /**
   * Select a choice option
   */
  static selectChoice(state: ScenarioEngineState, choiceId: string): ScenarioEngineState {
    const updatedState = ScenarioStateMachine.selectChoice(state, choiceId);
    const newState: ScenarioEngineState = {
      ...state,
      ...updatedState,
      lastUpdated: Date.now(),
    };
    this.saveDraft(newState);
    return newState;
  }

  /**
   * Submit choice and transition stage
   */
  static submitChoice(state: ScenarioEngineState, scenario: Scenario): ScenarioEngineState {
    const updatedState = ScenarioStateMachine.submitChoice(state, scenario);
    const newState: ScenarioEngineState = {
      ...state,
      ...updatedState,
      lastUpdated: Date.now(),
    };
    this.saveDraft(newState);
    return newState;
  }

  /**
   * Execute retry transition
   */
  static retry(state: ScenarioEngineState): ScenarioEngineState {
    const updatedState = ScenarioStateMachine.retry(state);
    const newState: ScenarioEngineState = {
      ...state,
      ...updatedState,
      lastUpdated: Date.now(),
    };
    this.saveDraft(newState);
    return newState;
  }

  /**
   * Direct transition to a specific stage (e.g. final_summary)
   */
  static transitionToStage(
    state: ScenarioEngineState,
    targetStageId: string,
    scenario: Scenario
  ): ScenarioEngineState {
    const updatedState = ScenarioStateMachine.transitionToStage(state, targetStageId, scenario);
    const newState: ScenarioEngineState = {
      ...state,
      ...updatedState,
      lastUpdated: Date.now(),
    };
    this.saveDraft(newState);
    return newState;
  }

  /**
   * Handle bookmark summary action (+20 XP award if not previously claimed for this scenario)
   */
  static async handleBookmark(
    state: ScenarioEngineState,
    scenario: Scenario,
    userId?: string
  ): Promise<ScenarioEngineState> {
    const result = await BookmarkService.toggleBookmark(scenario.summary, userId);
    let newEarnedXp = state.earnedXp;

    if (result.isNewlyClaimed) {
      newEarnedXp += XpCalculator.SUMMARY_BOOKMARK_XP;
    }

    const newState: ScenarioEngineState = {
      ...state,
      isBookmarked: result.bookmarked,
      earnedXp: newEarnedXp,
      lastUpdated: Date.now(),
    };
    this.saveDraft(newState);
    return newState;
  }

  /**
   * Complete scenario workflow: Single completion batch updates via Repositories & SyncManager orchestration
   */
  static async completeScenarioWorkflow(
    state: ScenarioEngineState,
    scenario: Scenario,
    userId?: string
  ): Promise<ScenarioEngineState> {
    // 1. Mark scenario completed in local cache and queue sync operation via progressService
    await progressService.markScenarioCompleted(
      scenario.id,
      scenario.categoryId,
      userId,
      state.exploredChoiceIds.length,
      state.retryCount
    );

    // 2. Clear transient local draft via ScenarioRepository
    this.clearDraft(scenario.id);

    // 3. Evaluate unlocked achievements passing retryCount and exploredChoiceIds.length
    const completedScenarioIds = progressService.getCompletedScenarioIds();
    const savedSummariesCount = BookmarkService.getSavedSummaries().length;

    const evaluatedBadges = AchievementEvaluator.evaluateAchievements(
      completedScenarioIds,
      savedSummariesCount,
      1, // current streak placeholder
      state.exploredChoiceIds.length,
      state.retryCount
    );

    const newlyUnlockedIds = evaluatedBadges
      .filter((b) => b.isUnlocked)
      .map((b) => b.id);

    if (newlyUnlockedIds.length > 0) {
      achievementRepository.unlockAchievementsLocal(newlyUnlockedIds);
    }

    // 4. Update user profile stats in local cache and queue sync via SyncManager if authenticated
    if (userId) {
      try {
        const userProfile =
          userRepository.getProfileFromLocalCache() || (await userRepository.getUserProfile(userId));

        if (userProfile) {
          const oldXp = userProfile.totalXP || 0;
          const oldStreak = userProfile.currentStreak || 0;
          const oldLastActive = userProfile.lastActiveDate || 0;

          const streakResult = StreakCalculator.evaluateStreak(oldStreak, oldLastActive, Date.now());
          const newXp = oldXp + XpCalculator.SCENARIO_COMPLETION_XP;

          const updatePayload: Record<string, any> = {
            totalXP: newXp,
            currentStreak: streakResult.currentStreak,
            lastActiveDate: streakResult.lastActiveDate,
          };

          // Update local cache
          userRepository.updateUserProfileLocal(userId, updatePayload);

          // Queue operations via SyncManager
          await syncManager.queueOperation("user", "UPDATE", updatePayload, userId);

          if (newlyUnlockedIds.length > 0) {
            await syncManager.queueOperation("achievement", "UPDATE", { achievementIds: newlyUnlockedIds }, userId);
          }

          // Trigger cloud synchronization
          syncManager.syncNow(userId).catch(() => { });
        }
      } catch (e) {
        console.error("Failed to execute completion user update via Orchestration Layer", e);
      }
    }

    return {
      ...state,
      isCompleted: true,
      earnedXp: state.earnedXp + XpCalculator.SCENARIO_COMPLETION_XP,
      lastUpdated: Date.now(),
    };
  }
}


