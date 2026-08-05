"use client";

import React, { useState } from "react";
import { SummaryData } from "@/lib/scenario/types";
import { SummaryCard } from "./SummaryCard";
import { XpToast } from "./XpToast";

export interface SummaryStageViewProps {
  summary: SummaryData;
  isBookmarked: boolean;
  onToggleBookmark: () => Promise<void>;
  onCompleteModule: () => Promise<void>;
  isTamil?: boolean;
}

export const SummaryStageView: React.FC<SummaryStageViewProps> = ({
  summary,
  isBookmarked,
  onToggleBookmark,
  onCompleteModule,
  isTamil = false,
}) => {
  const [showToast, setShowToast] = useState(false);

  const handleToggleBookmark = async () => {
    await onToggleBookmark();
    if (!isBookmarked) {
      setShowToast(true);
      setTimeout(() => setShowToast(false), 2200);
    }
  };

  return (
    <div className="space-y-6">
      {/* Toast Notification */}
      <XpToast isVisible={showToast} isTamil={isTamil} />

      {/* Summary Card Container */}
      <SummaryCard
        summary={summary}
        isBookmarked={isBookmarked}
        onToggleBookmark={handleToggleBookmark}
        isTamil={isTamil}
      />

      {/* Complete Module CTA */}
      <div>
        <button
          onClick={onCompleteModule}
          className="w-full rounded-xl bg-[#22C55E] py-3.5 px-6 text-sm font-bold text-black shadow-lg shadow-[#22C55E]/20 hover:bg-[#16A34A] transition-all"
        >
          {isTamil ? "காட்சியை நிறைவு செய்ய →" : "Complete Module →"}
        </button>
      </div>
    </div>
  );
};
