"use client";

import React from "react";
import { LegalRank } from "@/lib/progress/xpCalculator";
import { getLocalizedText } from "@/utils/language";

export interface ProfileSummaryCardProps {
  displayName: string;
  email: string;
  rank: LegalRank;
  totalXp: number;
  currentStreak: number;
  joinDate?: string;
  isTamil?: boolean;
  preferredLanguage?: string;
}

export const ProfileSummaryCard: React.FC<ProfileSummaryCardProps> = ({
  displayName,
  email,
  rank,
  totalXp,
  currentStreak,
  joinDate = "Member",
  isTamil = false,
  preferredLanguage = isTamil ? "ta" : "en",
}) => {
  const avatarLetter = (displayName || email || "U").charAt(0).toUpperCase();
  const rankTitleContent = getLocalizedText(rank.titleEn, rank.titleTa, preferredLanguage);

  return (
    <div className="rounded-2xl border border-white/10 bg-[#121714] p-5 sm:p-6 shadow-md">
      <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4">
        {/* User Info Avatar Stack */}
        <div className="flex items-center gap-4">
          <div className="flex h-14 w-14 shrink-0 items-center justify-center rounded-2xl bg-gradient-to-br from-[#22C55E] to-[#16A34A] text-xl font-extrabold text-black shadow-lg shadow-[#22C55E]/20">
            {avatarLetter}
          </div>

          <div>
            <h2 className="text-lg sm:text-xl font-extrabold text-white leading-tight">
              {displayName || (preferredLanguage === "ta" ? "சட்டக் கற்பவர்" : "Legal Learner")}
            </h2>
            <p className="text-xs text-gray-400 mb-1.5">{email}</p>

            <span className="inline-flex items-center gap-1.5 rounded-full border border-[#22C55E]/30 bg-[#22C55E]/10 px-3 py-0.5 text-xs font-bold text-[#22C55E]">
              🏆 {preferredLanguage === "ta" ? `நிலை ${rank.level}: ${rankTitleContent.primary}` : `Level ${rank.level}: ${rankTitleContent.primary}`}
              {rankTitleContent.secondary && ` / ${rankTitleContent.secondary}`}
            </span>
          </div>
        </div>

        {/* XP & Streak Stat Badges */}
        <div className="flex flex-wrap sm:flex-nowrap items-center gap-3 w-full sm:w-auto">
          {/* XP Badge */}
          <div className="flex-1 sm:flex-none rounded-xl border border-white/10 bg-black/40 px-4 py-2.5 text-center min-w-[100px]">
            <span className="text-[10px] font-semibold uppercase tracking-wider text-gray-400 block mb-0.5">
              {preferredLanguage === "ta" ? "அனுபவம்" : "Total XP"}
            </span>
            <span className="text-base font-extrabold text-[#22C55E]">
              ⚡ {totalXp}
            </span>
          </div>

          {/* Streak Badge */}
          <div className="flex-1 sm:flex-none rounded-xl border border-white/10 bg-black/40 px-4 py-2.5 text-center min-w-[100px]">
            <span className="text-[10px] font-semibold uppercase tracking-wider text-gray-400 block mb-0.5">
              {preferredLanguage === "ta" ? "தொடர்ச்சி" : "Streak"}
            </span>
            <span className="text-base font-extrabold text-amber-400">
              🔥 {currentStreak} {preferredLanguage === "ta" ? "நாட்கள்" : "Days"}
            </span>
          </div>
        </div>
      </div>
    </div>
  );
};
