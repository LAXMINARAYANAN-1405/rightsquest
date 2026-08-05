import {
  syncQueueRepository,
  SyncQueueRepository,
  SyncQueueItem,
  StorageDomain,
  OperationType,
} from "../repositories/SyncQueueRepository";
import { progressRepository } from "../repositories/ProgressRepository";
import { bookmarkRepository } from "../repositories/BookmarkRepository";
import { userRepository } from "../repositories/UserRepository";
import { achievementRepository } from "../repositories/AchievementRepository";
import { settingsRepository } from "../repositories/SettingsRepository";
import { ConflictResolver } from "./ConflictResolver";

export type SyncStatusState = "IDLE" | "SYNCING" | "OFFLINE" | "ERROR";

export interface SyncStatus {
  state: SyncStatusState;
  pendingCount: number;
  lastSyncedTimestamp?: number;
  error?: string;
}

/**
 * SyncManager
 * Exclusive synchronization coordinator for offline queueing, network event handling,
 * conflict resolution, and repository lifecycle synchronization drivers.
 * 
 * Compliant with ADR-003 and ADR-004.
 */
export class SyncManager {
  private static instance: SyncManager;
  private queueRepo: SyncQueueRepository;
  private isInitialized = false;
  private isOnline = true;
  private currentStatus: SyncStatus = {
    state: "IDLE",
    pendingCount: 0,
  };
  private statusListeners: Array<(status: SyncStatus) => void> = [];

  private constructor(queueRepo: SyncQueueRepository = syncQueueRepository) {
    this.queueRepo = queueRepo;
  }

  public static getInstance(): SyncManager {
    if (!SyncManager.instance) {
      SyncManager.instance = new SyncManager();
    }
    return SyncManager.instance;
  }

  /**
   * Initialize SyncManager, attach window network listeners, load persistent queue
   */
  async init(): Promise<void> {
    if (this.isInitialized) return;
    this.isInitialized = true;

    if (typeof window !== "undefined") {
      this.isOnline = navigator.onLine;

      window.addEventListener("online", () => this.handleReconnect());
      window.addEventListener("offline", () => this.handleOffline());
    }

    const pending = this.queueRepo.getPendingItems();
    this.updateStatus({
      state: this.isOnline ? "IDLE" : "OFFLINE",
      pendingCount: pending.length,
    });
  }

  /**
   * Enqueue an operation via SyncQueueRepository
   */
  async queueOperation(
    domain: StorageDomain,
    operation: OperationType,
    payload: Record<string, any>,
    userId: string
  ): Promise<void> {
    const item: SyncQueueItem = {
      id: `${Date.now()}_${Math.random().toString(36).substring(2, 9)}`,
      userId,
      domain,
      operation,
      payload,
      timestamp: Date.now(),
      retryCount: 0,
      status: "PENDING",
      deviceId: typeof window !== "undefined" ? window.navigator.userAgent : "SSR",
      appVersion: "1.0.0",
      schemaVersion: 1,
    };

    this.queueRepo.enqueue(item);
    const pending = this.queueRepo.getPendingItems();
    this.updateStatus({ pendingCount: pending.length });

    if (this.isOnline) {
      this.flushQueue().catch(() => {});
    }
  }

  /**
   * Trigger immediate flush and repository sync for all domains
   */
  async syncNow(userId: string): Promise<void> {
    if (!this.isOnline) {
      this.updateStatus({ state: "OFFLINE" });
      return;
    }
    this.updateStatus({ state: "SYNCING" });
    try {
      await this.flushQueue();
      await this.syncRepository("progress", userId);
      await this.syncRepository("bookmark", userId);
      await this.syncRepository("user", userId);
      await this.syncRepository("achievement", userId);
      await this.syncRepository("settings", userId);
      this.updateStatus({ state: "IDLE", lastSyncedTimestamp: Date.now() });
    } catch (e: any) {
      this.updateStatus({ state: "ERROR", error: e?.message || "Sync failed" });
    }
  }

  /**
   * Synchronize specific domain repository using ConflictResolver and Repositories
   */
  /**
   * Synchronize specific domain repository using ConflictResolver and Repositories
   */
  async syncRepository(domain: StorageDomain, userId: string): Promise<void> {
    if (!userId) return;

    switch (domain) {
      case "progress": {
        const localIds = progressRepository.getCompletedScenarioIds();
        const firestoreIds = await progressRepository.getCompletedScenariosFromRemote(userId);
        const merged = ConflictResolver.resolveCompletedScenarios(localIds, firestoreIds);
        progressRepository.saveToLocalCache(merged);

        // Bi-directional Push: Ensure any local completed IDs missing in remote are pushed to Firestore
        const unpushed = localIds.filter((id) => !firestoreIds.includes(id));
        for (const scenarioId of unpushed) {
          await progressRepository.saveCompletedScenarioToRemote(userId, {
            scenarioId,
            categoryId: "",
            completedAt: Date.now(),
          });
        }
        break;
      }
      case "bookmark": {
        const localSummaries = bookmarkRepository.getSavedSummaries();
        const localClaimed = bookmarkRepository.getClaimedBookmarkXpIds();
        const firestoreSummaries = await bookmarkRepository.getSavedSummariesFromRemote(userId);

        const mergedSummaries = ConflictResolver.resolveSavedSummaries(localSummaries, firestoreSummaries);
        const mergedClaimed = ConflictResolver.resolveClaimedBookmarkXpIds(localClaimed, []);

        bookmarkRepository.saveToLocalCache(mergedSummaries);
        bookmarkRepository.saveClaimedXpToLocalCache(mergedClaimed);
        break;
      }
      case "user": {
        const localProfile = userRepository.getProfileFromLocalCache();
        const remoteProfile = await userRepository.getUserProfile(userId);
        const resolved = ConflictResolver.resolveUserProfile(localProfile, remoteProfile);
        if (resolved) {
          userRepository.saveUserProfileLocal(resolved);
          // Bi-directional Push: If local totalXP or data exceeds remote profile, push to Firestore
          if (!remoteProfile || (localProfile && (localProfile.totalXP || 0) > (remoteProfile.totalXP || 0))) {
            await userRepository.saveUserProfileToRemote(resolved);
          }
        }
        break;
      }
      case "achievement": {
        const localBadges = achievementRepository.getUnlockedAchievementsFromCache();
        const remoteBadges = await achievementRepository.getUnlockedAchievementsFromRemote(userId);
        const merged = ConflictResolver.resolveUnlockedAchievements(localBadges, remoteBadges);
        achievementRepository.unlockAchievementsLocal(merged);

        // Bi-directional Push: Ensure local unlocked achievements are persisted remotely
        const unpushedBadges = localBadges.filter((id) => !remoteBadges.includes(id));
        if (unpushedBadges.length > 0) {
          await achievementRepository.unlockAchievementsRemote(userId, unpushedBadges);
        }
        break;
      }
      case "settings": {
        const localSettings = settingsRepository.getSettings();
        const resolved = ConflictResolver.resolveSettings(localSettings, {});
        settingsRepository.saveSettings(resolved);
        break;
      }
      case "scenario": {
        // Scenario drafts are local-device only
        break;
      }
    }
  }

  /**
   * Process a single queued sync operation to Firestore
   */
  private async processQueueItem(item: SyncQueueItem): Promise<void> {
    switch (item.domain) {
      case "progress": {
        if (item.payload?.scenarioId) {
          await progressRepository.saveCompletedScenarioToRemote(item.userId, {
            scenarioId: item.payload.scenarioId,
            categoryId: item.payload.categoryId || "",
            completedAt: item.payload.completedAt || Date.now(),
            exploredChoicesCount: item.payload.exploredChoicesCount,
            retryCount: item.payload.retryCount,
          });
        }
        break;
      }
      case "user": {
        await userRepository.updateUserProfileRemote(item.userId, item.payload);
        break;
      }
      case "achievement": {
        if (Array.isArray(item.payload?.achievementIds)) {
          await achievementRepository.unlockAchievementsRemote(item.userId, item.payload.achievementIds);
        }
        break;
      }
      case "bookmark": {
        if (item.payload?.summary) {
          await bookmarkRepository.saveSummary(item.payload as any, item.userId);
        }
        break;
      }
      default:
        break;
    }
  }

  /**
   * Flush and process pending queue items using repository sync drivers
   */
  async flushQueue(): Promise<void> {
    if (!this.isOnline) return;
    const pendingItems = this.queueRepo.getPendingItems();
    if (pendingItems.length === 0) return;

    this.updateStatus({ state: "SYNCING", pendingCount: pendingItems.length });

    for (const item of pendingItems) {
      try {
        this.queueRepo.updateItem(item.id, { status: "PROCESSING" });

        // 1. Process outbound queued mutation to Firestore
        await this.processQueueItem(item);

        // 2. Perform domain repository sync
        await this.syncRepository(item.domain, item.userId);

        this.queueRepo.dequeue(item.id);
      } catch (e: any) {
        this.queueRepo.updateItem(item.id, {
          status: "FAILED",
          retryCount: item.retryCount + 1,
          lastAttemptTimestamp: Date.now(),
          errorReason: e?.message || "Operation processing failed",
        });
      }
    }

    const remaining = this.queueRepo.getPendingItems();
    this.updateStatus({
      state: "IDLE",
      pendingCount: remaining.length,
      lastSyncedTimestamp: Date.now(),
    });
  }

  /**
   * Clear all queued items via SyncQueueRepository
   */
  clearQueue(): void {
    this.queueRepo.clearQueue();
    this.updateStatus({ pendingCount: 0 });
  }

  /**
   * Event handler invoked when browser fires 'online' event
   */
  async handleReconnect(): Promise<void> {
    this.isOnline = true;
    const pending = this.queueRepo.getPendingItems();
    this.updateStatus({ state: "IDLE", pendingCount: pending.length });
    await this.flushQueue();
  }

  /**
   * Event handler invoked when browser fires 'offline' event
   */
  private handleOffline(): void {
    this.isOnline = false;
    const pending = this.queueRepo.getPendingItems();
    this.updateStatus({ state: "OFFLINE", pendingCount: pending.length });
  }

  /**
   * Register a callback to listen to sync status updates
   */
  onSyncStatusChange(callback: (status: SyncStatus) => void): () => void {
    this.statusListeners.push(callback);
    callback(this.currentStatus);

    return () => {
      this.statusListeners = this.statusListeners.filter((cb) => cb !== callback);
    };
  }

  private updateStatus(partial: Partial<SyncStatus>): void {
    this.currentStatus = { ...this.currentStatus, ...partial };
    this.statusListeners.forEach((cb) => cb(this.currentStatus));
  }

  /** Expose current online status */
  public getIsOnline(): boolean {
    return this.isOnline;
  }

  /** Expose current sync status snapshot */
  public getStatus(): SyncStatus {
    return this.currentStatus;
  }
}

export const syncManager = SyncManager.getInstance();

