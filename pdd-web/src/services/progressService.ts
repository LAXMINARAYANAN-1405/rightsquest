import { progressRepository, ProgressRepository } from "@/lib/repositories/ProgressRepository";
import { SCENARIOS_METADATA } from "@/data/seed/scenarios";
import { syncManager } from "@/lib/sync/SyncManager";

export interface CategoryProgressInfo {
  categoryId: string;
  completedCount: number;
  totalCount: number;
  percentage: number;
}

class ProgressService {
  private repository: ProgressRepository;

  constructor(repository: ProgressRepository = progressRepository) {
    this.repository = repository;
  }

  /**
   * Get list of completed scenario IDs from persistence layer
   */
  getCompletedScenarioIds(): string[] {
    return this.repository.getCompletedScenarioIds();
  }

  /**
   * Check if a specific scenario is completed
   */
  isScenarioCompleted(scenarioId: string): boolean {
    return this.repository.isScenarioCompleted(scenarioId);
  }

  /**
   * Calculate category progress info (Business Logic)
   */
  getCategoryProgress(categoryId: string): CategoryProgressInfo {
    const completedIds = this.getCompletedScenarioIds();
    const categoryScenarios = SCENARIOS_METADATA.filter(
      (s) => s.categoryId === categoryId
    );
    const totalCount = categoryScenarios.length || 5;

    const completedCount = categoryScenarios.filter((s) =>
      completedIds.includes(s.id)
    ).length;

    const percentage = Math.round((completedCount / totalCount) * 100);

    return {
      categoryId,
      completedCount,
      totalCount,
      percentage,
    };
  }

  /**
   * Sync completed scenarios from Firestore for authenticated user via SyncManager
   */
  async syncFromFirestore(userId: string): Promise<string[]> {
    await syncManager.syncRepository("progress", userId);
    return this.getCompletedScenarioIds();
  }

  /**
   * Mark a scenario as completed (saves to local cache and queues sync operation via SyncManager if user authenticated)
   */
  async markScenarioCompleted(
    scenarioId: string,
    categoryId: string,
    userId?: string,
    exploredChoicesCount: number = 0,
    retryCount: number = 0
  ): Promise<void> {
    // 1. Update local repository cache
    this.repository.markScenarioCompleted(scenarioId, categoryId);

    // 2. Queue synchronization operation if user is authenticated (Orchestration Layer)
    if (userId) {
      const payload = {
        scenarioId,
        categoryId,
        completedAt: Date.now(),
        exploredChoicesCount,
        retryCount,
      };
      await syncManager.queueOperation("progress", "CREATE", payload, userId);
    }
  }
}

export const progressService = new ProgressService();


