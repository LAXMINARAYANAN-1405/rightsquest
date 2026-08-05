import { SummaryData } from "../scenario/types";
import { db, collections } from "../firebase";
import { doc, setDoc, deleteDoc, getDocs, collection, updateDoc, arrayUnion } from "firebase/firestore";

export interface SavedSummaryRecord {
  id: string; // scenarioId
  scenarioId: string;
  date: string; // ISO-8601
  status: string; // "SUCCESS"
  summary: SummaryData;
}

const LOCAL_STORAGE_SAVED_SUMMARIES_KEY = "rq_saved_summaries";
const LOCAL_STORAGE_CLAIMED_XP_KEY = "rq_claimed_bookmark_xp_ids";

/**
 * BookmarkRepository
 * Handles persistence for saved summary records and claimed bookmark XP IDs across
 * local storage (cache) and Cloud Firestore.
 * 
 * Compliant with Repository Coding Standard Version 1.0.
 */
export class BookmarkRepository {
  private static instance: BookmarkRepository;

  private constructor() {}

  public static getInstance(): BookmarkRepository {
    if (!BookmarkRepository.instance) {
      BookmarkRepository.instance = new BookmarkRepository();
    }
    return BookmarkRepository.instance;
  }

  /**
   * Reads saved summary records from local storage cache
   */
  getSavedSummaries(): SavedSummaryRecord[] {
    if (typeof window === "undefined") return [];
    try {
      const stored = localStorage.getItem(LOCAL_STORAGE_SAVED_SUMMARIES_KEY);
      if (stored) {
        return JSON.parse(stored);
      }
    } catch (e) {
      console.error("[BookmarkRepository] Failed to read saved summaries from localStorage", e);
    }
    return [];
  }

  /**
   * Reads claimed bookmark XP scenario IDs from local storage cache
   */
  getClaimedBookmarkXpIds(): string[] {
    if (typeof window === "undefined") return [];
    try {
      const stored = localStorage.getItem(LOCAL_STORAGE_CLAIMED_XP_KEY);
      if (stored) {
        return JSON.parse(stored);
      }
    } catch (e) {
      console.error("[BookmarkRepository] Failed to read claimed bookmark XP IDs from localStorage", e);
    }
    return [];
  }

  /**
   * Check if bookmark +20 XP was already claimed for a scenario ID
   */
  hasClaimedXp(scenarioId: string): boolean {
    const claimed = this.getClaimedBookmarkXpIds();
    return claimed.includes(scenarioId);
  }

  /**
   * Check if a scenario summary is currently bookmarked
   */
  isSummaryBookmarked(scenarioId: string): boolean {
    const saved = this.getSavedSummaries();
    return saved.some((s) => s.scenarioId === scenarioId);
  }

  /**
   * Directly write summaries array to local storage cache
   */
  saveToLocalCache(records: SavedSummaryRecord[]): void {
    if (typeof window === "undefined") return;
    try {
      localStorage.setItem(LOCAL_STORAGE_SAVED_SUMMARIES_KEY, JSON.stringify(records));
    } catch (e) {
      console.error("[BookmarkRepository] Failed to save summaries to localStorage", e);
    }
  }

  /**
   * Directly write claimed XP IDs array to local storage cache
   */
  saveClaimedXpToLocalCache(claimedList: string[]): void {
    if (typeof window === "undefined") return;
    try {
      localStorage.setItem(LOCAL_STORAGE_CLAIMED_XP_KEY, JSON.stringify(claimedList));
    } catch (e) {
      console.error("[BookmarkRepository] Failed to save claimed XP IDs to localStorage", e);
    }
  }

  /**
   * Save a summary record to local storage cache and Firestore
   */
  async saveSummary(
    record: SavedSummaryRecord,
    userId?: string,
    isNewlyClaimed: boolean = false
  ): Promise<void> {
    const current = this.getSavedSummaries();
    const updated = [record, ...current.filter((s) => s.scenarioId !== record.scenarioId)];
    this.saveToLocalCache(updated);

    if (isNewlyClaimed) {
      const claimedList = Array.from(new Set([...this.getClaimedBookmarkXpIds(), record.scenarioId]));
      this.saveClaimedXpToLocalCache(claimedList);
    }

    if (db && userId) {
      try {
        const docRef = doc(db, collections.savedSummaries(userId), record.scenarioId);
        await setDoc(docRef, {
          id: record.id,
          scenarioId: record.scenarioId,
          date: record.date,
          status: record.status,
          summary: record.summary,
        });

        if (isNewlyClaimed) {
          const userDocRef = doc(db, collections.user(userId));
          await updateDoc(userDocRef, {
            claimedBookmarkXpIds: arrayUnion(record.scenarioId),
          });
        }
      } catch (e) {
        console.error("[BookmarkRepository] Failed to save bookmark to Firestore", e);
      }
    }
  }

  /**
   * Delete a saved summary record from local storage cache and Firestore
   */
  async deleteSummary(scenarioId: string, userId?: string): Promise<SavedSummaryRecord[]> {
    const current = this.getSavedSummaries();
    const updated = current.filter((s) => s.scenarioId !== scenarioId);

    this.saveToLocalCache(updated);

    if (db && userId) {
      try {
        const docRef = doc(db, collections.savedSummaries(userId), scenarioId);
        await deleteDoc(docRef);
      } catch (e) {
        console.error("[BookmarkRepository] Failed to delete bookmark from Firestore", e);
      }
    }

    return updated;
  }

  /**
   * Fetch saved summary records from Firestore for authenticated user (Pure Remote Getter)
   */
  async getSavedSummariesFromRemote(userId: string): Promise<SavedSummaryRecord[]> {
    if (!db || !userId) return [];
    try {
      const savedCollectionPath = collections.savedSummaries(userId);
      const snapshot = await getDocs(collection(db, savedCollectionPath));
      const firestoreRecords: SavedSummaryRecord[] = [];

      snapshot.forEach((docSnap) => {
        const data = docSnap.data();
        if (data.summary || data.scenarioId) {
          firestoreRecords.push({
            id: docSnap.id,
            scenarioId: data.scenarioId || docSnap.id,
            date: data.date || new Date().toISOString(),
            status: data.status || "SUCCESS",
            summary: data.summary || {
              scenarioId: data.scenarioId || docSnap.id,
              situationEn: data.titleEn || "Saved Summary",
              situationTa: data.titleTa || "சேமிக்கப்பட்ட சுருக்கம்",
              actionsEn: data.actionsEn || ["Review key legal points"],
              actionsTa: data.actionsTa || ["முக்கிய விவரங்களை மதிப்பாய்வு செய்க"],
              documentsEn: data.documentsEn || ["Proof of agreement"],
              documentsTa: data.documentsTa || ["ஒப்பந்த ஆதாரம்"],
            },
          });
        }
      });

      return firestoreRecords;
    } catch (e) {
      console.error("[BookmarkRepository] Failed to fetch saved summaries from Firestore", e);
      return [];
    }
  }
}

export const bookmarkRepository = BookmarkRepository.getInstance();
