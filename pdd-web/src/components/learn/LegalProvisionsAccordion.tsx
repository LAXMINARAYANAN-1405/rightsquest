"use client";

import React, { useState } from "react";
import { LegalFact } from "@/data/seed/legalFacts";
import { getLocalizedText } from "@/utils/language";

export interface LegalProvisionsAccordionProps {
  facts: LegalFact[];
  preferredLanguage?: string;
}

export const LegalProvisionsAccordion: React.FC<LegalProvisionsAccordionProps> = ({
  facts,
  preferredLanguage = "en",
}) => {
  const [expandedId, setExpandedId] = useState<string | null>(facts.length > 0 ? facts[0].id : null);
  const isTamil = preferredLanguage === "ta";

  const toggleFact = (id: string) => {
    setExpandedId((prev) => (prev === id ? null : id));
  };

  if (!facts || facts.length === 0) {
    return null;
  }

  return (
    <div className="rounded-2xl border border-white/10 bg-[#121714] p-5 sm:p-6 mb-8">
      <div className="flex items-center gap-3 mb-5 border-b border-white/5 pb-4">
        <span className="flex h-9 w-9 items-center justify-center rounded-xl bg-[#22C55E]/15 text-lg text-[#22C55E]">
          💡
        </span>
        <div>
          <h3 className="text-base sm:text-lg font-bold text-white">
            {isTamil ? "முக்கிய சட்ட விதிகள் & உரிமைகள்" : "Key Legal Provisions & Statutory Rights"}
          </h3>
          <p className="text-xs text-gray-400">
            {isTamil
              ? `${facts.length} அத்தியாவசிய சட்ட உண்மைகள் மற்றும் சட்ட ஆதாரங்கள்.`
              : `${facts.length} key statutory provisions citing Indian laws and Acts.`}
          </p>
        </div>
      </div>

      <div className="space-y-3">
        {facts.map((fact, index) => {
          const isExpanded = expandedId === fact.id;
          const textContent = getLocalizedText(fact.textEn, fact.textTa, preferredLanguage);
          const sourceContent = getLocalizedText(fact.sourceEn || "", fact.sourceTa || "", preferredLanguage);

          return (
            <div
              key={fact.id}
              className={`rounded-xl border transition-all duration-200 overflow-hidden ${
                isExpanded
                  ? "border-[#22C55E]/40 bg-[#161F1A]"
                  : "border-white/5 bg-white/[0.02] hover:border-white/15"
              }`}
            >
              {/* Header Button */}
              <button
                onClick={() => toggleFact(fact.id)}
                className="flex w-full items-center justify-between p-4 text-left font-medium text-white transition-colors"
                aria-expanded={isExpanded}
              >
                <div className="flex items-center gap-3 pr-4">
                  <span className="flex h-6 w-6 shrink-0 items-center justify-center rounded-md bg-white/5 text-xs font-semibold text-[#22C55E] border border-white/10">
                    {index + 1}
                  </span>
                  <span className="text-xs sm:text-sm font-semibold leading-snug">
                    {textContent.primary}
                  </span>
                </div>
                <span className="text-xs text-gray-400 transition-transform duration-200 shrink-0">
                  {isExpanded ? "▲" : "▼"}
                </span>
              </button>

              {/* Expanded Panel */}
              {isExpanded && (
                <div className="px-4 pb-4 pt-1 border-t border-white/5 text-xs text-gray-300 leading-relaxed bg-black/20">
                  {textContent.secondary && (
                    <p className="mb-3 text-gray-300 font-normal border-l-2 border-[#22C55E]/40 pl-3 py-0.5">
                      {textContent.secondary}
                    </p>
                  )}

                  {/* Legal Source Citation Badge */}
                  {sourceContent.primary && (
                    <div className="mt-2 flex items-center gap-2">
                      <span className="text-gray-400 font-medium">📜 {isTamil ? "சட்ட ஆதாரம்:" : "Statutory Source:"}</span>
                      <span className="inline-block rounded-md bg-[#22C55E]/10 px-2 py-0.5 font-semibold text-[#22C55E] border border-[#22C55E]/20">
                        {sourceContent.primary}
                        {sourceContent.secondary && ` / ${sourceContent.secondary}`}
                      </span>
                    </div>
                  )}
                </div>
              )}
            </div>
          );
        })}
      </div>
    </div>
  );
};
