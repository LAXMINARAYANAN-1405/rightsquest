"use client";

import React from "react";
import { LegalRank } from "@/lib/progress/xpCalculator";
import { getLocalizedText } from "@/utils/language";

export interface WelcomeHeaderProps {
  displayName: string;
  rank: LegalRank;
  totalXp: number;
  currentStreak: number;
  isTamil?: boolean;
  preferredLanguage?: string;
}

export function getDynamicGreeting(displayName: string, isTamil: boolean = false): string {
  const hour = new Date().getHours();
  if (hour >= 5 && hour < 12) {
    return isTamil ? `காலை வணக்கம், ${displayName}! 👋` : `Good Morning, ${displayName}! 👋`;
  }
  if (hour >= 12 && hour < 17) {
    return isTamil ? `மதிய வணக்கம், ${displayName}! 👋` : `Good Afternoon, ${displayName}! 👋`;
  }
  if (hour >= 17 && hour < 21) {
    return isTamil ? `மாலை வணக்கம், ${displayName}! 👋` : `Good Evening, ${displayName}! 👋`;
  }
  return isTamil ? `மீண்டும் வருக, ${displayName}! 🌙` : `Welcome back, ${displayName}! 🌙`;
}

export function getNextLevelXpTarget(xp: number): number {
  if (xp < 500) return 500;
  if (xp < 1000) return 1000;
  if (xp < 2000) return 2000;
  if (xp < 3500) return 3500;
  if (xp < 5000) return 5000;
  return 5000;
}

export const WelcomeHeader: React.FC<WelcomeHeaderProps> = ({
  displayName,
  rank,
  totalXp,
  currentStreak,
  isTamil = false,
  preferredLanguage = isTamil ? "ta" : "en",
}) => {
  const greeting = getDynamicGreeting(displayName, preferredLanguage === "ta");
  const nextLevelXp = getNextLevelXpTarget(totalXp);
  const isMaxLevel = rank.level === 6;

  const rankTitleContent = getLocalizedText(rank.titleEn, rank.titleTa, preferredLanguage);

  return (
    <div className="relative overflow-hidden rounded-2xl border border-white/10 bg-[#121714] p-6 sm:p-8 shadow-xl">
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-6">
        {/* User Dynamic Greeting & Description */}
        <div className="space-y-3 flex-1">
          <div className="inline-flex items-center gap-2 rounded-full border border-[#22C55E]/30 bg-[#22C55E]/10 px-3 py-1 text-xs font-semibold text-[#22C55E]">
            <span>Level {rank.level}</span>
            <span>•</span>
            <span>
              {rankTitleContent.primary}
              {rankTitleContent.secondary && ` / ${rankTitleContent.secondary}`}
            </span>
          </div>

          <h1 className="text-2xl sm:text-3xl font-extrabold text-white tracking-tight">
            {greeting}
          </h1>

          <p className="text-xs sm:text-sm text-gray-400 max-w-xl">
            {preferredLanguage === "ta"
              ? "உங்கள் சட்ட உரிமைகள் மற்றும் பாதுகாப்புப் பயிற்சிகளைத் தொடருங்கள்."
              : "Continue your journey to master legal rights and statutory protections."}
          </p>

          {/* Level Progress Bar Sub-section */}
          <div className="pt-2 max-w-md space-y-1.5">
            <div className="flex items-center justify-between text-xs text-gray-300">
              <span className="font-semibold text-gray-400">
                {preferredLanguage === "ta" ? "அடுத்த நிலைக்கு முன்னேற்றம்" : "Level Progress"}
              </span>
              <span className="font-bold text-[#22C55E]">
                {totalXp} / {nextLevelXp} XP {isMaxLevel ? "(Max)" : ""}
              </span>
            </div>

            <div className="h-2 w-full overflow-hidden rounded-full bg-white/10">
              <div
                className="h-full rounded-full bg-[#22C55E] transition-all duration-500"
                style={{ width: `${rank.percentage}%` }}
              />
            </div>
          </div>
        </div>

        {/* Level Stats Badges */}
        <div className="flex flex-wrap items-center gap-3">
          {/* XP Pill */}
          <div className="flex items-center gap-2 rounded-xl border border-white/10 bg-black/40 px-4 py-3 shadow-inner">
            <span className="text-xl">⚡</span>
            <div>
              <span className="text-[10px] font-semibold uppercase tracking-wider text-gray-400 block">
                {preferredLanguage === "ta" ? "புள்ளிகள்" : "Total XP"}
              </span>
              <span className="text-sm font-bold text-white">{totalXp} XP</span>
            </div>
          </div>

          {/* Streak Pill */}
          <div className="flex items-center gap-2 rounded-xl border border-white/10 bg-black/40 px-4 py-3 shadow-inner">
            <span className="text-xl">🔥</span>
            <div>
              <span className="text-[10px] font-semibold uppercase tracking-wider text-gray-400 block">
                {preferredLanguage === "ta" ? "தொடர்ச்சி" : "Streak"}
              </span>
              <span className="text-sm font-bold text-amber-400">
                {currentStreak} {preferredLanguage === "ta" ? "நாட்கள்" : "Days"}
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
