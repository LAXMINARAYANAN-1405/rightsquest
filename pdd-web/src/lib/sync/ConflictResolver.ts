import { SavedSummaryRecord } from "../bookmarks/bookmarkService";
import { UserProfile } from "@/types/auth";
import { AppSettings } from "../repositories/SettingsRepository";
import { StreakCalculator } from "../progress/streakCalculator";

/**
 * ConflictResolver
 * Implements deterministic conflict resolution algorithms for the Synchronization Layer.
 * 
 * Compliant with ADR-003 and ADR-004.
 */
export class ConflictResolver {
  /**
   * 1. Completed Scenarios: Set Union Merge
   */
  static resolveCompletedScenarios(localIds: string[], remoteIds: string[]): string[] {
    return Array.from(new Set([...localIds, ...remoteIds]));
  }

  /**
   * 2. Saved Summaries: Set Union Merge by scenarioId
   */
  static resolveSavedSummaries(
    localSummaries: SavedSummaryRecord[],
    remoteSummaries: SavedSummaryRecord[]
  ): SavedSummaryRecord[] {
    const summaryMap = new Map<string, SavedSummaryRecord>();

    for (const item of localSummaries) {
      summaryMap.set(item.scenarioId, item);
    }

    for (const item of remoteSummaries) {
      const existing = summaryMap.get(item.scenarioId);
      const itemTime = item.date ? new Date(item.date).getTime() : 0;
      const existingTime = existing?.date ? new Date(existing.date).getTime() : 0;

      if (!existing || itemTime > existingTime) {
        summaryMap.set(item.scenarioId, item);
      }
    }

    return Array.from(summaryMap.values());
  }

  /**
   * 3. Claimed Bookmark XP IDs: Set Union Merge
   */
  static resolveClaimedBookmarkXpIds(localClaimed: string[], remoteClaimed: string[]): string[] {
    return Array.from(new Set([...localClaimed, ...remoteClaimed]));
  }

  /**
   * 4. Unlocked Achievements: Set Union Merge
   */
  static resolveUnlockedAchievements(localBadges: string[], remoteBadges: string[]): string[] {
    return Array.from(new Set([...localBadges, ...remoteBadges]));
  }

  /**
   * 5. Total XP: Monotonic Max Growth
   */
  static resolveTotalXp(localXp: number = 0, remoteXp: number = 0): number {
    return Math.max(localXp, remoteXp);
  }

  /**
   * 6. User Profile (Streak & Stats): Latest lastActiveDate with Streak Evaluation
   * 7. Language Preference: Last-Write-Wins using timestamp
   */
  static resolveUserProfile(
    localProfile: UserProfile | null,
    remoteProfile: UserProfile | null
  ): UserProfile | null {
    if (!localProfile) return remoteProfile;
    if (!remoteProfile) return localProfile;

    const mergedXp = this.resolveTotalXp(localProfile.totalXP || 0, remoteProfile.totalXP || 0);

    const localLastActive = localProfile.lastActiveDate || 0;
    const remoteLastActive = remoteProfile.lastActiveDate || 0;

    let finalStreak = 1;
    let finalLastActive = Date.now();

    if (remoteLastActive >= localLastActive) {
      const streakResult = StreakCalculator.evaluateStreak(
        remoteProfile.currentStreak || 1,
        remoteLastActive,
        Date.now()
      );
      finalStreak = streakResult.currentStreak;
      finalLastActive = streakResult.lastActiveDate;
    } else {
      const streakResult = StreakCalculator.evaluateStreak(
        localProfile.currentStreak || 1,
        localLastActive,
        Date.now()
      );
      finalStreak = streakResult.currentStreak;
      finalLastActive = streakResult.lastActiveDate;
    }

    // Language Preference: Last-Write-Wins (timestamp comparison)
    const localLangTs = (localProfile as any).languageTimestamp || 0;
    const remoteLangTs = (remoteProfile as any).languageTimestamp || 0;
    const preferredLanguage =
      remoteLangTs > localLangTs
        ? remoteProfile.preferredLanguage
        : localProfile.preferredLanguage;

    return {
      ...localProfile,
      ...remoteProfile,
      totalXP: mergedXp,
      currentStreak: finalStreak,
      lastActiveDate: finalLastActive,
      preferredLanguage: preferredLanguage || localProfile.preferredLanguage || "en",
    };
  }

  /**
   * 8. Theme / Accessibility Settings: Local Device Priority
   */
  static resolveSettings(localSettings: AppSettings, remoteSettings: Partial<AppSettings>): AppSettings {
    // Local device priority overrides remote settings for device-specific hardware options
    return {
      ...remoteSettings,
      ...localSettings,
    };
  }

  /**
   * 9. Scenario Drafts: Local Device Only (No synchronization)
   */
  static resolveScenarioDraft<T>(localDraft: T | null): T | null {
    return localDraft;
  }
}
