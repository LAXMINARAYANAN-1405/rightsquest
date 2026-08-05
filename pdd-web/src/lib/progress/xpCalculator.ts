export interface LegalRank {
  level: number;
  titleEn: string;
  titleTa: string;
  labelEn: string;
  labelTa: string;
  percentage: number;
}

export class XpCalculator {
  static SCENARIO_COMPLETION_XP = 100;
  static SUMMARY_BOOKMARK_XP = 20;

  /**
   * Calculate Total XP formula: (Completed Scenarios * 100) + (Saved Summaries * 20)
   */
  static calculateTotalXp(completedCount: number, savedSummariesCount: number): number {
    return (completedCount * this.SCENARIO_COMPLETION_XP) + (savedSummariesCount * this.SUMMARY_BOOKMARK_XP);
  }

  /**
   * Evaluates Legal Rank Level (1 to 6) based on Total XP matching AchievementManager.kt
   */
  static getRankForXp(xp: number): LegalRank {
    if (xp < 500) {
      return {
        level: 1,
        titleEn: "Beginner",
        titleTa: "தொடக்கநிலை",
        labelEn: "Explore your first laws!",
        labelTa: "உங்கள் முதல் சட்டங்களை ஆராயுங்கள்!",
        percentage: Math.min(Math.round((xp * 100) / 500), 100),
      };
    }
    if (xp < 1000) {
      return {
        level: 2,
        titleEn: "Aware Citizen",
        titleTa: "விழிப்புணர்வுள்ள குடிமகன்",
        labelEn: "Awareness is power!",
        labelTa: "விழிப்புணர்வே சக்தி!",
        percentage: Math.min(Math.round(((xp - 500) * 100) / 500), 100),
      };
    }
    if (xp < 2000) {
      return {
        level: 3,
        titleEn: "Rights Explorer",
        titleTa: "உரிமை ஆய்வாளர்",
        labelEn: "Diving deeper into rights!",
        labelTa: "உரிமைகளில் ஆழமாக முழுகுதல்!",
        percentage: Math.min(Math.round(((xp - 1000) * 100) / 1000), 100),
      };
    }
    if (xp < 3500) {
      return {
        level: 4,
        titleEn: "Legal Advocate",
        titleTa: "சட்ட ஆதரவாளர்",
        labelEn: "Advocating for justice!",
        labelTa: "நீதிக்காக வாதிடுதல்!",
        percentage: Math.min(Math.round(((xp - 2000) * 100) / 1500), 100),
      };
    }
    if (xp < 5000) {
      return {
        level: 5,
        titleEn: "Rights Defender",
        titleTa: "உரிமை பாதுகாவலர்",
        labelEn: "Standing up for the vulnerable!",
        labelTa: "பாதிக்கப்படக்கூடியவர்களுக்காக நிற்பது!",
        percentage: Math.min(Math.round(((xp - 3500) * 100) / 1500), 100),
      };
    }
    return {
      level: 6,
      titleEn: "Justice Guardian",
      titleTa: "நீதி காவலர்",
      labelEn: "A pillar of legal literacy!",
      labelTa: "சட்ட விழிப்புணர்வின் தூண்!",
      percentage: 100,
    };
  }
}
