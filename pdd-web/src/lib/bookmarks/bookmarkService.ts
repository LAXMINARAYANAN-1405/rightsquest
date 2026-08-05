import { SummaryData } from "../scenario/types";
import { bookmarkRepository, BookmarkRepository, SavedSummaryRecord } from "../repositories/BookmarkRepository";
import { syncManager } from "../sync/SyncManager";

export type { SavedSummaryRecord };

export class BookmarkService {
  private static repository: BookmarkRepository = bookmarkRepository;

  /**
   * Reads saved summary records from local storage cache via BookmarkRepository
   */
  static getSavedSummaries(): SavedSummaryRecord[] {
    return this.repository.getSavedSummaries();
  }

  /**
   * Reads claimed bookmark XP scenario IDs from local storage cache via BookmarkRepository
   */
  static getClaimedBookmarkXpIds(): string[] {
    return this.repository.getClaimedBookmarkXpIds();
  }

  /**
   * Check if bookmark +20 XP was already claimed for a scenario ID
   */
  static hasClaimedXp(scenarioId: string): boolean {
    return this.repository.hasClaimedXp(scenarioId);
  }

  /**
   * Check if a scenario summary is currently bookmarked
   */
  static isSummaryBookmarked(scenarioId: string): boolean {
    return this.repository.isSummaryBookmarked(scenarioId);
  }

  /**
   * Sync saved summaries from Firestore for authenticated user via SyncManager
   */
  static async syncFromFirestore(userId: string): Promise<SavedSummaryRecord[]> {
    await syncManager.syncRepository("bookmark", userId);
    return this.getSavedSummaries();
  }

  /**
   * Toggle a summary bookmark (handles business check for XP claim eligibility & delegates persistence)
   */
  static async toggleBookmark(
    summary: SummaryData,
    userId?: string
  ): Promise<{ bookmarked: boolean; isNewlyAdded: boolean; isNewlyClaimed: boolean }> {
    const isCurrentlyBookmarked = this.isSummaryBookmarked(summary.scenarioId);

    if (isCurrentlyBookmarked) {
      // Remove bookmark via repository
      await this.repository.deleteSummary(summary.scenarioId, userId);
      return { bookmarked: false, isNewlyAdded: false, isNewlyClaimed: false };
    } else {
      // Add new bookmark & check claimed XP status (Business decision)
      const alreadyClaimed = this.hasClaimedXp(summary.scenarioId);
      const isNewlyClaimed = !alreadyClaimed;

      const record: SavedSummaryRecord = {
        id: summary.scenarioId,
        scenarioId: summary.scenarioId,
        date: new Date().toISOString(),
        status: "SUCCESS",
        summary,
      };

      await this.repository.saveSummary(record, userId, isNewlyClaimed);
      return { bookmarked: true, isNewlyAdded: true, isNewlyClaimed };
    }
  }

  /**
   * Delete a saved summary by scenarioId via BookmarkRepository
   */
  static async deleteSummary(scenarioId: string, userId?: string): Promise<SavedSummaryRecord[]> {
    return this.repository.deleteSummary(scenarioId, userId);
  }
}

