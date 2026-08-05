"use client";

import React from "react";
import { AchievementBadge } from "@/lib/achievements/achievementEvaluator";
import { getLocalizedText } from "@/utils/language";

export interface AchievementDetailModalProps {
  isOpen: boolean;
  badge: AchievementBadge | null;
  onClose: () => void;
  isTamil?: boolean;
  preferredLanguage?: string;
}

export const AchievementDetailModal: React.FC<AchievementDetailModalProps> = ({
  isOpen,
  badge,
  onClose,
  isTamil = false,
  preferredLanguage = isTamil ? "ta" : "en",
}) => {
  if (!isOpen || !badge) return null;

  const isUnlocked = badge.isUnlocked;
  const pct = Math.min(Math.round((badge.currentProgress / badge.maxProgress) * 100), 100);

  const titleContent = getLocalizedText(badge.titleEn, badge.titleTa, preferredLanguage);
  const descContent = getLocalizedText(badge.descriptionEn, badge.descriptionTa, preferredLanguage);

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/70 backdrop-blur-sm p-4">
      <div className="w-full max-w-sm rounded-2xl border border-white/10 bg-[#121714] p-6 text-center shadow-2xl">
        {/* Badge Icon Header */}
        <div
          className={`mx-auto mb-4 flex h-20 w-20 items-center justify-center rounded-3xl text-4xl border shadow-inner ${
            isUnlocked ? "bg-[#22C55E]/20 border-[#22C55E]/40" : "bg-white/5 border-white/10"
          }`}
        >
          {badge.icon}
        </div>

        {/* Title */}
        <h3 className="text-xl font-extrabold text-white mb-1">
          {titleContent.primary}
        </h3>
        {titleContent.secondary && (
          <p className="text-sm text-gray-400 font-medium mb-1">
            {titleContent.secondary}
          </p>
        )}

        <span
          className={`inline-block rounded-full px-3 py-0.5 text-xs font-bold mb-4 ${
            isUnlocked
              ? "bg-[#22C55E]/20 text-[#22C55E] border border-[#22C55E]/30"
              : "bg-white/10 text-gray-400"
          }`}
        >
          {isUnlocked ? (preferredLanguage === "ta" ? "✅ சாதனை பெறப்பட்டது" : "✅ Achievement Unlocked") : (preferredLanguage === "ta" ? "🔒 பூட்டப்பட்டுள்ளது" : "🔒 Locked Badge")}
        </span>

        {/* Description */}
        <div className="text-xs sm:text-sm text-gray-300 mb-5 leading-relaxed space-y-1">
          <p>{descContent.primary}</p>
          {descContent.secondary && (
            <p className="text-xs text-gray-400 italic">
              {descContent.secondary}
            </p>
          )}
        </div>

        {/* Progress Bar */}
        <div className="mb-6 rounded-xl border border-white/10 bg-black/40 p-3">
          <div className="flex justify-between text-xs font-semibold text-gray-300 mb-1">
            <span>{preferredLanguage === "ta" ? "முன்னேற்றம்:" : "Requirement Progress:"}</span>
            <span className={isUnlocked ? "text-[#22C55E]" : "text-amber-400"}>
              {badge.currentProgress} / {badge.maxProgress} ({pct}%)
            </span>
          </div>

          <div className="h-2 w-full rounded-full bg-white/10 overflow-hidden">
            <div
              className={`h-full rounded-full transition-all ${
                isUnlocked ? "bg-[#22C55E]" : "bg-amber-400"
              }`}
              style={{ width: `${pct}%` }}
            />
          </div>
        </div>

        <button
          onClick={onClose}
          className="w-full rounded-xl bg-white/10 py-2.5 text-xs font-bold text-white hover:bg-white/20 transition-all"
        >
          {preferredLanguage === "ta" ? "மூடவும்" : "Close"}
        </button>
      </div>
    </div>
  );
};
