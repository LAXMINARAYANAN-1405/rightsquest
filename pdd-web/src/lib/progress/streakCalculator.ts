export interface StreakResult {
  currentStreak: number;
  lastActiveDate: number;
  isIncremented: boolean;
}

export class StreakCalculator {
  /**
   * Updates streak count matching AchievementManager.kt timestamp rules
   */
  static evaluateStreak(
    currentStreak: number,
    lastActiveDate: number,
    now: number = Date.now()
  ): StreakResult {
    if (lastActiveDate <= 0) {
      return {
        currentStreak: 1,
        lastActiveDate: now,
        isIncremented: true,
      };
    }

    const diffMs = now - lastActiveDate;
    const diffHours = diffMs / (1000 * 60 * 60);

    // Same day activity (less than 24 hours) -> streak unchanged
    if (diffHours < 24) {
      return {
        currentStreak: Math.max(1, currentStreak),
        lastActiveDate: now,
        isIncremented: false,
      };
    }

    // Consecutive day activity (between 24h and 48h) -> increment streak
    if (diffHours >= 24 && diffHours <= 48) {
      return {
        currentStreak: currentStreak + 1,
        lastActiveDate: now,
        isIncremented: true,
      };
    }

    // Lapsed activity (> 48 hours) -> reset streak to 1
    return {
      currentStreak: 1,
      lastActiveDate: now,
      isIncremented: true,
    };
  }
}
