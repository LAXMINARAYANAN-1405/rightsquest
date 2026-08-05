"use client";

import React from "react";

export type LibraryTabType = "facts" | "summaries";

export interface LibraryTabsProps {
  activeTab: LibraryTabType;
  onTabChange: (tab: LibraryTabType) => void;
  factsCount: number;
  summariesCount: number;
  isTamil?: boolean;
}

export const LibraryTabs: React.FC<LibraryTabsProps> = ({
  activeTab,
  onTabChange,
  factsCount,
  summariesCount,
  isTamil = false,
}) => {
  return (
    <div className="flex border-b border-white/10 mb-6">
      <button
        onClick={() => onTabChange("facts")}
        className={`flex items-center gap-2 border-b-2 px-5 py-3 text-xs sm:text-sm font-bold transition-all ${
          activeTab === "facts"
            ? "border-[#22C55E] text-[#22C55E]"
            : "border-transparent text-gray-400 hover:text-white"
        }`}
      >
        <span>📖</span>
        <span>{isTamil ? "சட்ட விதிகளின் விவரங்கள்" : "Legal Facts"}</span>
        <span className="rounded-full bg-white/10 px-2 py-0.5 text-[11px] font-semibold text-gray-300">
          {factsCount}
        </span>
      </button>

      <button
        onClick={() => onTabChange("summaries")}
        className={`flex items-center gap-2 border-b-2 px-5 py-3 text-xs sm:text-sm font-bold transition-all ${
          activeTab === "summaries"
            ? "border-[#22C55E] text-[#22C55E]"
            : "border-transparent text-gray-400 hover:text-white"
        }`}
      >
        <span>📚</span>
        <span>{isTamil ? "சேமிக்கப்பட்ட சுருக்கங்கள்" : "Saved Summaries"}</span>
        <span className="rounded-full bg-white/10 px-2 py-0.5 text-[11px] font-semibold text-gray-300">
          {summariesCount}
        </span>
      </button>
    </div>
  );
};
