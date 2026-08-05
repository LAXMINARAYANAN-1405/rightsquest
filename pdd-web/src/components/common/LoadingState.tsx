"use client";

import React from "react";

export interface LoadingStateProps {
  messageEn?: string;
  messageTa?: string;
  isTamil?: boolean;
}

export const LoadingState: React.FC<LoadingStateProps> = ({
  messageEn = "Loading RightsQuest content...",
  messageTa = "விவரங்கள் ஏற்றப்படுகின்றன...",
  isTamil = false,
}) => {
  return (
    <div className="flex min-h-[300px] w-full flex-col items-center justify-center p-6 text-center">
      <div className="h-10 w-10 animate-spin rounded-full border-3 border-[#22C55E] border-t-transparent mb-3" />
      <span className="text-xs font-semibold text-gray-400">
        {isTamil ? messageTa : messageEn}
      </span>
    </div>
  );
};
