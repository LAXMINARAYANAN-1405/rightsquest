import { db, collections } from "../firebase";
import { doc, getDoc, updateDoc, arrayUnion } from "firebase/firestore";

const LOCAL_STORAGE_UNLOCKED_ACHIEVEMENTS_KEY = "rq_unlocked_achievements";

/**
 * AchievementRepository
 * Handles persistence for unlocked achievement badge IDs across local cache (localStorage)
 * and Cloud Firestore (users/{uid}.unlockedAchievements).
 * 
 * Compliant with Repository Coding Standard Version 1.0.
 */
export class AchievementRepository {
  private static instance: AchievementRepository;

  private constructor() {}

  public static getInstance(): AchievementRepository {
    if (!AchievementRepository.instance) {
      AchievementRepository.instance = new AchievementRepository();
    }
    return AchievementRepository.instance;
  }

  /**
   * Reads unlocked achievement IDs from local storage cache
   */
  getUnlockedAchievementsFromCache(): string[] {
    if (typeof window === "undefined") return [];
    try {
      const stored = localStorage.getItem(LOCAL_STORAGE_UNLOCKED_ACHIEVEMENTS_KEY);
      if (stored) {
        return JSON.parse(stored);
      }
    } catch (e) {
      console.error("[AchievementRepository] Failed to read unlocked achievements from localStorage", e);
    }
    return [];
  }

  /**
   * Save unlocked achievement IDs to local storage cache
   */
  saveToLocalCache(achievementIds: string[]): void {
    if (typeof window === "undefined") return;
    try {
      localStorage.setItem(LOCAL_STORAGE_UNLOCKED_ACHIEVEMENTS_KEY, JSON.stringify(achievementIds));
    } catch (e) {
      console.error("[AchievementRepository] Failed to save unlocked achievements to localStorage", e);
    }
  }

  /**
   * Fetch unlocked achievement IDs from Firestore for authenticated user (Pure Remote Getter)
   */
  async getUnlockedAchievementsFromRemote(userId: string): Promise<string[]> {
    if (!db || !userId) return [];

    try {
      const docRef = doc(db, collections.user(userId));
      const snapshot = await getDoc(docRef);

      if (snapshot.exists()) {
        const data = snapshot.data();
        return Array.isArray(data.unlockedAchievements)
          ? data.unlockedAchievements
          : [];
      }
      return [];
    } catch (e) {
      console.error("[AchievementRepository] Failed to fetch unlocked achievements from Firestore", e);
      return [];
    }
  }

  /**
   * Persist newly unlocked achievement IDs to local storage cache
   */
  unlockAchievementsLocal(achievementIds: string[]): void {
    if (achievementIds.length === 0) return;
    const current = this.getUnlockedAchievementsFromCache();
    const updated = Array.from(new Set([...current, ...achievementIds]));
    this.saveToLocalCache(updated);
  }

  /**
   * Persist newly unlocked achievement IDs to Firestore (Pure Remote Helper for SyncManager)
   */
  async unlockAchievementsRemote(userId: string, achievementIds: string[]): Promise<void> {
    if (!db || !userId || achievementIds.length === 0) return;
    try {
      const docRef = doc(db, collections.user(userId));
      await updateDoc(docRef, {
        unlockedAchievements: arrayUnion(...achievementIds),
      });
    } catch (e) {
      console.error("[AchievementRepository] Failed to persist unlocked achievements to Firestore", e);
    }
  }

  /**
   * Backward-compatible helper: saves locally and updates remote if connected
   */
  async unlockAchievements(userId: string, achievementIds: string[]): Promise<void> {
    this.unlockAchievementsLocal(achievementIds);
    await this.unlockAchievementsRemote(userId, achievementIds);
  }
}

export const achievementRepository = AchievementRepository.getInstance();

