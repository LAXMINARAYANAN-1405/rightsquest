"use client";

import React from "react";
import { LegalFact } from "@/data/seed/legalFacts";
import { getLocalizedText } from "@/utils/language";

export interface LegalFactCardProps {
  fact: LegalFact;
  isTamil?: boolean;
  preferredLanguage?: string;
}

export const LegalFactCard: React.FC<LegalFactCardProps> = ({
  fact,
  isTamil = false,
  preferredLanguage = isTamil ? "ta" : "en",
}) => {
  const textContent = getLocalizedText(fact.textEn, fact.textTa, preferredLanguage);
  const sourceContent = getLocalizedText(fact.sourceEn || "", fact.sourceTa || "", preferredLanguage);

  // Format category badge label
  const categoryLabel = fact.categoryId
    .replace(/-/g, " ")
    .toUpperCase();

  return (
    <div className="flex flex-col justify-between rounded-2xl border border-white/10 bg-[#121714] p-5 sm:p-6 shadow-md hover:border-white/20 transition-all duration-200">
      <div>
        {/* Category Badge & Citation Tag Header */}
        <div className="flex flex-wrap items-center justify-between gap-2 mb-3">
          <span className="inline-flex items-center gap-1 rounded-lg border border-[#22C55E]/30 bg-[#22C55E]/10 px-2.5 py-1 text-[11px] font-bold text-[#22C55E]">
            📜 {categoryLabel}
          </span>
          {sourceContent.primary && (
            <span className="text-[11px] font-semibold text-gray-400 truncate max-w-[200px]" title={sourceContent.primary}>
              ⚖️ {sourceContent.primary}
            </span>
          )}
        </div>

        {/* Content Paragraphs */}
        <div className="text-xs sm:text-sm text-gray-200 leading-relaxed font-medium mb-3 space-y-1">
          <p>{textContent.primary}</p>
          {textContent.secondary && (
            <p className="text-xs text-gray-400 font-normal italic">
              {textContent.secondary}
            </p>
          )}
        </div>
      </div>

      {/* Statutory Source Footer Citation */}
      {sourceContent.primary && (
        <div className="mt-4 pt-3 border-t border-white/5 flex items-center justify-between text-[11px] text-gray-400">
          <span>{preferredLanguage === "ta" ? "சட்ட ஆதாரம்:" : "Statutory Citation:"}</span>
          <span className="font-semibold text-gray-200">
            {sourceContent.primary}
            {sourceContent.secondary && ` / ${sourceContent.secondary}`}
          </span>
        </div>
      )}
    </div>
  );
};
