"use client";

import React from "react";
import { AchievementBadge } from "@/lib/achievements/achievementEvaluator";
import { getLocalizedText } from "@/utils/language";

export interface AchievementCardProps {
  badge: AchievementBadge;
  onClick: (badge: AchievementBadge) => void;
  isTamil?: boolean;
  preferredLanguage?: string;
}

export const AchievementCard: React.FC<AchievementCardProps> = ({
  badge,
  onClick,
  isTamil = false,
  preferredLanguage = isTamil ? "ta" : "en",
}) => {
  const isUnlocked = badge.isUnlocked;
  const pct = Math.min(Math.round((badge.currentProgress / badge.maxProgress) * 100), 100);

  const titleContent = getLocalizedText(badge.titleEn, badge.titleTa, preferredLanguage);
  const descContent = getLocalizedText(badge.descriptionEn, badge.descriptionTa, preferredLanguage);

  return (
    <button
      onClick={() => onClick(badge)}
      className={`group flex flex-col justify-between rounded-2xl border p-4 text-left transition-all duration-200 ${
        isUnlocked
          ? "border-[#22C55E]/40 bg-[#16241B] shadow-md hover:border-[#22C55E]"
          : "border-white/10 bg-[#121714] opacity-60 hover:opacity-100 hover:border-white/20"
      }`}
    >
      <div>
        {/* Icon & Unlocked Status Badge Header */}
        <div className="flex items-center justify-between gap-2 mb-2.5">
          <span
            className={`flex h-11 w-11 shrink-0 items-center justify-center rounded-2xl text-2xl transition-all ${
              isUnlocked ? "bg-[#22C55E]/20 border border-[#22C55E]/40" : "bg-white/5 border border-white/10"
            }`}
          >
            {badge.icon}
          </span>

          <span
            className={`rounded-full px-2 py-0.5 text-[10px] font-bold ${
              isUnlocked
                ? "bg-[#22C55E]/20 text-[#22C55E] border border-[#22C55E]/30"
                : "bg-white/10 text-gray-400"
            }`}
          >
            {isUnlocked ? (preferredLanguage === "ta" ? "✅ பெறப்பட்டது" : "Unlocked") : `${badge.currentProgress}/${badge.maxProgress}`}
          </span>
        </div>

        {/* Title & Description */}
        <h4 className="text-sm font-extrabold text-white leading-snug mb-1">
          {titleContent.primary}
        </h4>
        {titleContent.secondary && (
          <p className="text-xs text-gray-400 font-normal mb-1">
            {titleContent.secondary}
          </p>
        )}

        <div className="text-xs text-gray-300 line-clamp-2 leading-relaxed space-y-0.5">
          <p>{descContent.primary}</p>
          {descContent.secondary && (
            <p className="text-xs text-gray-400 italic">
              {descContent.secondary}
            </p>
          )}
        </div>
      </div>

      {/* Progress Bar */}
      <div className="mt-3 pt-2.5 border-t border-white/5">
        <div className="h-1.5 w-full rounded-full bg-white/10 overflow-hidden">
          <div
            className={`h-full rounded-full transition-all ${
              isUnlocked ? "bg-[#22C55E]" : "bg-amber-400"
            }`}
            style={{ width: `${pct}%` }}
          />
        </div>
      </div>
    </button>
  );
};
