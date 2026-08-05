"use client";

import React from "react";

export interface CompletionBadgeProps {
  completedCount: number;
  totalCount: number;
  percentage: number;
  isTamil?: boolean;
  className?: string;
}

export const CompletionBadge: React.FC<CompletionBadgeProps> = ({
  completedCount,
  totalCount,
  percentage,
  isTamil = false,
  className = "",
}) => {
  const isAllDone = completedCount >= totalCount;

  return (
    <div
      className={`inline-flex items-center gap-2 rounded-xl border px-3 py-1.5 text-xs font-semibold ${
        isAllDone
          ? "border-[#2ECC71]/30 bg-[#2ECC71]/15 text-[#2ECC71]"
          : "border-[#22C55E]/30 bg-[#22C55E]/15 text-[#22C55E]"
      } ${className}`}
    >
      <span>{isAllDone ? "🏆" : "🎓"}</span>
      <span>
        {isTamil
          ? `${completedCount}/${totalCount} முடிந்தது (${percentage}%)`
          : `${completedCount}/${totalCount} Completed (${percentage}%)`}
      </span>
    </div>
  );
};
