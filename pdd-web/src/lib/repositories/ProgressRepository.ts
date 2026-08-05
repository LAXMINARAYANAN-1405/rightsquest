import { db, collections } from "../firebase";
import { collection, getDocs, doc, setDoc } from "firebase/firestore";

const LOCAL_STORAGE_COMPLETED_KEY = "rq_completed_scenarios";

/**
 * ProgressRepository
 * Handles persistence for completed scenario IDs across local cache (localStorage)
 * and cloud storage (Firestore users/{uid}/completed_scenarios).
 * 
 * Compliant with Repository Coding Standard Version 1.0.
 */
export class ProgressRepository {
  private static instance: ProgressRepository;

  private constructor() {}

  public static getInstance(): ProgressRepository {
    if (!ProgressRepository.instance) {
      ProgressRepository.instance = new ProgressRepository();
    }
    return ProgressRepository.instance;
  }

  /**
   * Get list of completed scenario IDs from local storage cache
   */
  getCompletedScenarioIds(): string[] {
    if (typeof window === "undefined") return [];
    try {
      const stored = localStorage.getItem(LOCAL_STORAGE_COMPLETED_KEY);
      if (stored) {
        return JSON.parse(stored);
      }
    } catch (e) {
      console.error("[ProgressRepository] Failed to read completed scenarios from localStorage", e);
    }
    return [];
  }

  /**
   * Check if a specific scenario is completed
   */
  isScenarioCompleted(scenarioId: string): boolean {
    const ids = this.getCompletedScenarioIds();
    return ids.includes(scenarioId);
  }

  /**
   * Directly write completed scenario IDs array to local storage cache
   */
  saveToLocalCache(ids: string[]): void {
    if (typeof window === "undefined") return;
    try {
      localStorage.setItem(LOCAL_STORAGE_COMPLETED_KEY, JSON.stringify(ids));
    } catch (e) {
      console.error("[ProgressRepository] Failed to save completed scenarios to localStorage", e);
    }
  }

  /**
   * Fetch completed scenario IDs from Firestore for authenticated user (Pure Remote Getter)
   */
  async getCompletedScenariosFromRemote(userId: string): Promise<string[]> {
    if (!db || !userId) return [];

    try {
      const colPath = collections.completedScenarios(userId);
      const colRef = collection(db, colPath);
      const snapshot = await getDocs(colRef);
      return snapshot.docs.map((doc) => doc.id);
    } catch (e) {
      console.error("[ProgressRepository] Failed to fetch completed scenarios from Firestore", e);
      return [];
    }
  }

  /**
   * Mark a scenario as completed in local cache
   */
  markScenarioCompleted(scenarioId: string, categoryId: string): void {
    const current = this.getCompletedScenarioIds();
    if (!current.includes(scenarioId)) {
      const updated = [...current, scenarioId];
      this.saveToLocalCache(updated);
    }
  }

  /**
   * Save completed scenario document to Firestore (Pure Remote Helper for SyncManager)
   */
  async saveCompletedScenarioToRemote(
    userId: string,
    payload: {
      scenarioId: string;
      categoryId: string;
      completedAt: number;
      exploredChoicesCount?: number;
      retryCount?: number;
    }
  ): Promise<void> {
    if (!db || !userId) return;
    try {
      const docRef = doc(db, collections.completedScenarios(userId), payload.scenarioId);
      await setDoc(docRef, {
        scenarioId: payload.scenarioId,
        categoryId: payload.categoryId,
        completedAt: payload.completedAt || Date.now(),
        exploredChoicesCount: payload.exploredChoicesCount ?? 0,
        retryCount: payload.retryCount ?? 0,
      });
    } catch (e) {
      console.error("[ProgressRepository] Failed to save completed scenario to Firestore", e);
    }
  }
}

export const progressRepository = ProgressRepository.getInstance();
