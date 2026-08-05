export type StorageDomain =
  | "progress"
  | "bookmark"
  | "user"
  | "achievement"
  | "settings"
  | "scenario";

export type OperationType = "CREATE" | "UPDATE" | "DELETE";

export type QueueItemStatus = "PENDING" | "PROCESSING" | "FAILED";

export interface SyncQueueItem {
  id: string;
  userId: string;
  domain: StorageDomain;
  operation: OperationType;
  payload: Record<string, any>;
  timestamp: number;
  retryCount: number;
  lastAttemptTimestamp?: number;
  status: QueueItemStatus;
  errorReason?: string;
  deviceId: string;
  appVersion: string;
  schemaVersion: number;
}

const LOCAL_STORAGE_QUEUE_KEY = "rq_sync_queue";

/**
 * SyncQueueRepository
 * Infrastructure repository encapsulating storage persistence for the offline synchronization queue
 * in localStorage under key 'rq_sync_queue'.
 * 
 * Compliant with Repository Coding Standard Version 1.0, ADR-003, and ADR-004.
 */
export class SyncQueueRepository {
  private static instance: SyncQueueRepository;

  private constructor() {}

  public static getInstance(): SyncQueueRepository {
    if (!SyncQueueRepository.instance) {
      SyncQueueRepository.instance = new SyncQueueRepository();
    }
    return SyncQueueRepository.instance;
  }

  /**
   * Reads all queue items from local storage
   */
  getQueue(): SyncQueueItem[] {
    if (typeof window === "undefined") return [];
    try {
      const stored = localStorage.getItem(LOCAL_STORAGE_QUEUE_KEY);
      if (stored) {
        return JSON.parse(stored);
      }
    } catch (e) {
      console.error("[SyncQueueRepository] Failed to read sync queue from localStorage", e);
    }
    return [];
  }

  /**
   * Save complete queue array to local storage
   */
  saveQueue(items: SyncQueueItem[]): void {
    if (typeof window === "undefined") return;
    try {
      localStorage.setItem(LOCAL_STORAGE_QUEUE_KEY, JSON.stringify(items));
    } catch (e) {
      console.error("[SyncQueueRepository] Failed to save sync queue to localStorage", e);
    }
  }

  /**
   * Enqueue a new item to local storage queue (handles deduplication per domain + entity)
   */
  enqueue(item: SyncQueueItem): void {
    const queue = this.getQueue();
    // Deduplicate: replace pending operation for same domain & entity if matching payload ID
    const entityId = item.payload?.id || item.payload?.scenarioId;
    const filtered = entityId
      ? queue.filter(
          (q) =>
            !(
              q.domain === item.domain &&
              q.operation === item.operation &&
              q.status === "PENDING" &&
              (q.payload?.id === entityId || q.payload?.scenarioId === entityId)
            )
        )
      : queue;

    const updated = [...filtered, item];
    this.saveQueue(updated);
  }

  /**
   * Remove an item from the queue by ID
   */
  dequeue(itemId: string): void {
    const queue = this.getQueue();
    const updated = queue.filter((q) => q.id !== itemId);
    this.saveQueue(updated);
  }

  /**
   * Update fields of a specific queue item
   */
  updateItem(itemId: string, updates: Partial<SyncQueueItem>): void {
    const queue = this.getQueue();
    const updated = queue.map((q) => (q.id === itemId ? { ...q, ...updates } : q));
    this.saveQueue(updated);
  }

  /**
   * Fetch only PENDING queue items
   */
  getPendingItems(): SyncQueueItem[] {
    const queue = this.getQueue();
    return queue.filter((q) => q.status === "PENDING");
  }

  /**
   * Clear all items from the queue
   */
  clearQueue(): void {
    if (typeof window === "undefined") return;
    try {
      localStorage.removeItem(LOCAL_STORAGE_QUEUE_KEY);
    } catch (e) {
      console.error("[SyncQueueRepository] Failed to clear sync queue from localStorage", e);
    }
  }
}

export const syncQueueRepository = SyncQueueRepository.getInstance();
