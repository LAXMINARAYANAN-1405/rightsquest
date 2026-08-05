"use client";

import React from "react";

export interface StatisticsCardsProps {
  completedScenariosCount: number;
  savedSummariesCount: number;
  totalXp: number;
  unlockedBadgesCount: number;
  currentStreak: number;
  isTamil?: boolean;
}

export const StatisticsCards: React.FC<StatisticsCardsProps> = ({
  completedScenariosCount,
  savedSummariesCount,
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
    },
    {
      icon: "📚",
      titleEn: "Bookmarked Summaries",
      titleTa: "சேமிக்கப்பட்ட சுருக்கங்கள்",
      value: `${savedSummariesCount}`,
      color: "text-amber-400",
    },
    {
      icon: "⚡",
      titleEn: "Total XP Earned",
      titleTa: "மொத்த அனுபவ புள்ளிகள்",
      value: `${totalXp} XP`,
      color: "text-[#22C55E]",
    },
    {
      icon: "🏆",
      titleEn: "Badges Earned",
      titleTa: "பெறப்பட்ட பதக்கங்கள்",
      value: `${unlockedBadgesCount} / 11`,
      color: "text-blue-400",
    },
  ];

  return (
    <div className="grid grid-cols-2 sm:grid-cols-4 gap-4">
      {stats.map((stat, idx) => (
        <div
          key={idx}
          className="rounded-2xl border border-white/10 bg-[#121714] p-4 text-center shadow-md"
        >
          <span className="text-2xl mb-1 block">{stat.icon}</span>
          <span className="text-[11px] font-semibold text-gray-400 block mb-0.5">
            {isTamil ? stat.titleTa : stat.titleEn}
          </span>
          <span className={`text-lg font-extrabold ${stat.color}`}>
            {stat.value}
          </span>
        </div>
      ))}
    </div>
  );
};
