"use client";

import React from "react";
import { LegalRank } from "@/lib/progress/xpCalculator";
import { getLocalizedText } from "@/utils/language";

export interface LiteracyRankCardProps {
  rank: LegalRank;
  totalXp: number;
  isTamil?: boolean;
  preferredLanguage?: string;
}

export const LiteracyRankCard: React.FC<LiteracyRankCardProps> = ({
  rank,
  totalXp,
  isTamil = false,
  preferredLanguage = isTamil ? "ta" : "en",
}) => {
  const getNextRankThreshold = (level: number) => {
    switch (level) {
      case 1: return 500;
      case 2: return 1000;
      case 3: return 2000;
      case 4: return 3500;
      case 5: return 5000;
      case 6: return 5000;
      default: return 500;
    }
  };

  const nextThreshold = getNextRankThreshold(rank.level);
  const isMaxRank = rank.level === 6;

  const titleContent = getLocalizedText(rank.titleEn, rank.titleTa, preferredLanguage);
  const labelContent = getLocalizedText(rank.labelEn, rank.labelTa, preferredLanguage);

  return (
    <div className="rounded-2xl border border-white/10 bg-[#121714] p-5 sm:p-6 shadow-md">
      <div className="flex items-center justify-between gap-4 mb-4">
        <div>
          <span className="text-[11px] font-bold text-[#22C55E] uppercase tracking-wider block mb-1">
            {preferredLanguage === "ta" ? "சட்ட விழிப்புணர்வு நிலை" : "Legal Literacy Rank"}
          </span>
          <h3 className="text-xl font-extrabold text-white">
            {titleContent.primary}
          </h3>
          {titleContent.secondary && (
            <p className="text-sm font-semibold text-[#22C55E] mt-0.5">
              {titleContent.secondary}
            </p>
          )}
          <p className="text-xs text-gray-300 mt-0.5">
            {labelContent.primary}
          </p>
          {labelContent.secondary && (
            <p className="text-xs text-gray-400 italic">
              {labelContent.secondary}
            </p>
          )}
        </div>

        <div className="flex h-12 w-12 shrink-0 items-center justify-center rounded-2xl bg-[#22C55E]/15 text-2xl text-[#22C55E] border border-[#22C55E]/30">
          🎓
        </div>
      </div>

      {/* Progress Bar & Threshold */}
      <div>
        <div className="flex justify-between text-xs font-semibold text-gray-300 mb-1.5">
          <span>
            {preferredLanguage === "ta" ? `தற்போதைய அனுபவம்: ${totalXp} XP` : `Current XP: ${totalXp} XP`}
          </span>
          <span>
            {isMaxRank
              ? preferredLanguage === "ta" ? "உச்ச நிலை அடைந்தது!" : "Max Rank Achieved!"
              : preferredLanguage === "ta" ? `அடுத்த நிலை: ${nextThreshold} XP` : `Next Rank: ${nextThreshold} XP`}
          </span>
        </div>

        <div className="h-3 w-full rounded-full bg-white/10 overflow-hidden">
          <div
            className="h-full rounded-full bg-gradient-to-r from-[#22C55E] to-[#16A34A] transition-all duration-500"
            style={{ width: `${rank.percentage}%` }}
          />
        </div>

        <p className="text-[11px] text-gray-400 mt-2">
          {preferredLanguage === "ta"
            ? `அடுத்த நிலையை அடைய ${Math.max(0, nextThreshold - totalXp)} XP தேவை.`
            : `${Math.max(0, nextThreshold - totalXp)} XP required for next rank upgrade.`}
        </p>
      </div>
    </div>
  );
};
