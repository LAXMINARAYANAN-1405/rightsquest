/**
 * Language utility for RightsQuest Web
 * Provides centralized helpers to handle 'en', 'ta', and 'both' language display.
 */

export type LanguageMode = "en" | "ta" | "both";

export interface LocalizedContent {
  primary: string;
  secondary?: string;
  isBilingual: boolean;
}

/**
 * Returns localized primary and optional secondary text based on user preference.
 */
export function getLocalizedText(
  en: string,
  ta: string,
  preferredLanguage: string = "en"
): LocalizedContent {
  if (preferredLanguage === "ta") {
    return {
      primary: ta || en,
      isBilingual: false,
    };
  }

  if (preferredLanguage === "both") {
    if (ta && ta !== en) {
      return {
        primary: en,
        secondary: ta,
        isBilingual: true,
      };
    }
    return {
      primary: en,
      isBilingual: false,
    };
  }

  return {
    primary: en,
    isBilingual: false,
  };
}

/**
 * Helper to combine bilingual string arrays (e.g. actionsEn/actionsTa, documentsEn/documentsTa)
 */
export function getLocalizedList(
  enList: string[] = [],
  taList: string[] = [],
  preferredLanguage: string = "en"
): Array<{ primary: string; secondary?: string }> {
  if (preferredLanguage === "ta") {
    return (taList.length > 0 ? taList : enList).map((item) => ({ primary: item }));
  }

  if (preferredLanguage === "both") {
    return enList.map((item, index) => {
      const taItem = taList[index];
      return {
        primary: item,
        secondary: taItem && taItem !== item ? taItem : undefined,
      };
    });
  }

  return enList.map((item) => ({ primary: item }));
}
