import { ContentLoader } from "@/services/contentLoader";

export interface LegalFact {
  id: string;
  categoryId: string;
  textEn: string;
  textTa: string;
  sourceEn?: string;
  sourceTa?: string;
}

/**
 * Standalone Legal Facts sourced dynamically from ContentLoader (legal_facts.json)
 */
export const LEGAL_FACTS: LegalFact[] = ContentLoader.getAllLegalFacts();
