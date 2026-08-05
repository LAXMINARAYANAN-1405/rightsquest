"use client";

import React from "react";

export interface QuickStatsProps {
  completedScenariosCount: number;
  totalXp: number;
  unlockedBadgesCount: number;
  currentStreak: number;
  isTamil?: boolean;
}

export const QuickStats: React.FC<QuickStatsProps> = ({
  completedScenariosCount,
  totalXp,
  unlockedBadgesCount,
  currentStreak,
  isTamil = false,
}) => {
  const stats = [
    {
      icon: "🎯",
      titleEn: "Scenarios Completed",
      titleTa: "முடிந்த காட்சிகள்",
      value: `${completedScenariosCount} / 20`,
      color: "text-[#22C55E]",
      bg: "bg-[#22C55E]/10",
      border: "border-[#22C55E]/20",
    },
    {
      icon: "⚡",
      titleEn: "Total XP",
      titleTa: "மொத்த அனுபவ புள்ளிகள்",
      value: `${totalXp} XP`,
      color: "text-white",
      bg: "bg-white/10",
      border: "border-white/20",
    },
    {
      icon: "🏆",
      titleEn: "Badges Earned",
      titleTa: "பெறப்பட்ட பதக்கங்கள்",
      value: `${unlockedBadgesCount} / 11`,
      color: "text-blue-400",
      bg: "bg-blue-500/10",
      border: "border-blue-500/20",
    },
    {
      icon: "🔥",
      titleEn: "Current Streak",
      titleTa: "தற்போதைய தொடர்ச்சி",
      value: `${currentStreak} ${isTamil ? "நாட்கள்" : "Days"}`,
      color: "text-amber-400",
      bg: "bg-amber-500/10",
      border: "border-amber-500/20",
    },
  ];

  return (
    <div className="space-y-3">
      <h3 className="text-xs font-extrabold uppercase tracking-wider text-gray-400 px-1">
        {isTamil ? "விரைவு புள்ளியியல்" : "Quick Stats"}
      </h3>

      <div className="grid grid-cols-2 sm:grid-cols-4 gap-4">
        {stats.map((stat, idx) => (
          <div
            key={idx}
            className="rounded-2xl border border-white/10 bg-[#121714] p-5 text-center shadow-lg transition-all hover:border-white/20"
          >
            <div className={`mx-auto mb-2 flex h-10 w-10 items-center justify-center rounded-xl ${stat.bg} ${stat.border} border text-xl`}>
              {stat.icon}
            </div>

            <span className="text-[11px] font-semibold text-gray-400 block mb-1">
              {isTamil ? stat.titleTa : stat.titleEn}
            </span>

            <span className={`text-lg sm:text-xl font-extrabold ${stat.color}`}>
              {stat.value}
            </span>
          </div>
        ))}
      </div>
    </div>
  );
};
