import { ContentLoader } from "@/services/contentLoader";

export interface LawCategory {
  id: string;
  titleEn: string;
  titleTa: string;
  descriptionEn: string;
  descriptionTa: string;
  icon: string;
  level: string;
}

/**
 * Seed Law Categories sourced dynamically from ContentLoader (categories.json)
 */
export const LAW_CATEGORIES: LawCategory[] = ContentLoader.getCategories();
