export interface AchievementBadge {
  id: string;
  icon: string;
  titleEn: string;
  titleTa: string;
  descriptionEn: string;
  descriptionTa: string;
  maxProgress: number;
  currentProgress: number;
  isUnlocked: boolean;
}

export const DEFAULT_ACHIEVEMENTS: AchievementBadge[] = [
  {
    id: "first_scenario",
    icon: "🚶",
    titleEn: "First Steps",
    titleTa: "முதல் படிகள்",
    descriptionEn: "Complete your first legal scenario.",
    descriptionTa: "உங்கள் முதல் சட்டக் காட்சியினை நிறைவு செய்யுங்கள்.",
    maxProgress: 1,
    currentProgress: 0,
    isUnlocked: false,
  },
  {
    id: "sharp_mind",
    icon: "🧠",
    titleEn: "Careful Thinker",
    titleTa: "கவனமான சிந்தனையாளர்",
    descriptionEn: "Explore at least 3 choices in a single scenario session.",
    descriptionTa: "ஒரு காட்சியில் 3 மாற்றுத் தேர்வுகளை ஆராயுங்கள்.",
    maxProgress: 1,
    currentProgress: 0,
    isUnlocked: false,
  },
  {
    id: "second_chance",
    icon: "🔄",
    titleEn: "Second Chance",
    titleTa: "இரண்டாவது வாய்ப்பு",
    descriptionEn: "Successfully complete a scenario after at least 1 retry.",
    descriptionTa: "குறைந்தபட்சம் ஒரு முறை மீண்டும் முயற்சித்த பிறகு வெற்றிகரமாக முடிக்கவும்.",
    maxProgress: 1,
    currentProgress: 0,
    isUnlocked: false,
  },
  {
    id: "persistent_learner",
    icon: "🌱",
    titleEn: "Growth Mindset",
    titleTa: "வளர்ச்சி மனப்பான்மை",
    descriptionEn: "Complete 3 scenarios where you learned from warnings and retried.",
    descriptionTa: "எச்சரிக்கைகளிலிருந்து கற்றுக்கொண்டு மீண்டும் முயற்சித்த 3 காட்சிகளை முடிக்கவும்.",
    maxProgress: 3,
    currentProgress: 0,
    isUnlocked: false,
  },
  {
    id: "rent_defender",
    icon: "🏠",
    titleEn: "Rent Defender",
    titleTa: "வாடகை பாதுகாவலர்",
    descriptionEn: "Complete all Rent & Tenancy scenarios.",
    descriptionTa: "அனைத்து வாடகை மற்றும் குத்தகை காட்சிகளையும் நிறைவு செய்யுங்கள்.",
    maxProgress: 5,
    currentProgress: 0,
    isUnlocked: false,
  },
  {
    id: "wage_warrior",
    icon: "💼",
    titleEn: "Wage Warrior",
    titleTa: "ஊதியப் போராளி",
    descriptionEn: "Complete all Wage & Salary scenarios.",
    descriptionTa: "அனைத்து ஊதியம் மற்றும் சம்பள காட்சிகளையும் நிறைவு செய்யுங்கள்.",
    maxProgress: 5,
    currentProgress: 0,
    isUnlocked: false,
  },
  {
    id: "consumer_expert",
    icon: "🛍️",
    titleEn: "Consumer Expert",
    titleTa: "நுகர்வோர் நிபுணர்",
    descriptionEn: "Complete all Consumer Protection scenarios.",
    descriptionTa: "அனைத்து நுகர்வோர் பாதுகாப்பு காட்சிகளையும் நிறைவு செய்யுங்கள்.",
    maxProgress: 5,
    currentProgress: 0,
    isUnlocked: false,
  },
  {
    id: "posh_protector",
    icon: "🛡️",
    titleEn: "POSH Protector",
    titleTa: "POSH பாதுகாவலர்",
    descriptionEn: "Complete all POSH Act scenarios.",
    descriptionTa: "அனைத்து POSH சட்டக் காட்சிகளையும் நிறைவு செய்யுங்கள்.",
    maxProgress: 5,
    currentProgress: 0,
    isUnlocked: false,
  },
  {
    id: "summary_keeper",
    icon: "📚",
    titleEn: "Summary Keeper",
    titleTa: "சுருக்கக் காப்பாளர்",
    descriptionEn: "Save 5 legal summaries to your bookmarks.",
    descriptionTa: "உங்கள் புக்மார்க்குகளில் 5 சட்டச் சுருக்கங்களைச் சேமிக்கவும்.",
    maxProgress: 5,
    currentProgress: 0,
    isUnlocked: false,
  },
  {
    id: "seven_day_streak",
    icon: "🔥",
    titleEn: "Consistent Scholar",
    titleTa: "சீரான அறிஞர்",
    descriptionEn: "Maintain a 7-day learning streak.",
    descriptionTa: "7 நாள் கற்றல் தொடர்ச்சியைப் பராமரிக்கவும்.",
    maxProgress: 7,
    currentProgress: 0,
    isUnlocked: false,
  },
  {
    id: "ten_scenarios",
    icon: "🎓",
    titleEn: "Legal Scholar",
    titleTa: "சட்ட அறிஞர்",
    descriptionEn: "Complete 10 total legal scenarios.",
    descriptionTa: "மொத்தம் 10 சட்டக் காட்சிகளை நிறைவு செய்யுங்கள்.",
    maxProgress: 10,
    currentProgress: 0,
    isUnlocked: false,
  },
];

export class AchievementEvaluator {
  /**
   * Evaluates all 11 badges against current user activity parameters
   */
  static evaluateAchievements(
    completedScenarioIds: string[],
    savedSummariesCount: number,
    currentStreak: number,
    lastSessionExploredCount: number = 0,
    lastSessionRetryCount: number = 0
  ): AchievementBadge[] {
    const distinctCompleted = Array.from(new Set(completedScenarioIds));
    const totalCompleted = distinctCompleted.length;

    // Helper counts per category
    const rentCompleted = distinctCompleted.filter((id) => id.startsWith("rent_")).length;
    const wageCompleted = distinctCompleted.filter((id) => id.startsWith("wage_")).length;
    const consumerCompleted = distinctCompleted.filter((id) => id.startsWith("consumer_")).length;
    const poshCompleted = distinctCompleted.filter((id) => id.startsWith("posh_")).length;

    return DEFAULT_ACHIEVEMENTS.map((badge) => {
      let progress = badge.currentProgress;

      switch (badge.id) {
        case "first_scenario":
          progress = totalCompleted >= 1 ? 1 : 0;
          break;
        case "ten_scenarios":
          progress = Math.min(totalCompleted, 10);
          break;
        case "sharp_mind":
          progress = lastSessionExploredCount >= 3 ? 1 : badge.currentProgress;
          break;
        case "second_chance":
          progress = lastSessionRetryCount >= 1 ? 1 : badge.currentProgress;
          break;
        case "rent_defender":
          progress = Math.min(rentCompleted, 5);
          break;
        case "wage_warrior":
          progress = Math.min(wageCompleted, 5);
          break;
        case "consumer_expert":
          progress = Math.min(consumerCompleted, 5);
          break;
        case "posh_protector":
          progress = Math.min(poshCompleted, 5);
          break;
        case "summary_keeper":
          progress = Math.min(savedSummariesCount, 5);
          break;
        case "seven_day_streak":
          progress = Math.min(currentStreak, 7);
          break;
        default:
          break;
      }

      const isUnlocked = progress >= badge.maxProgress;

      return {
        ...badge,
        currentProgress: progress,
        isUnlocked,
      };
    });
  }
}
