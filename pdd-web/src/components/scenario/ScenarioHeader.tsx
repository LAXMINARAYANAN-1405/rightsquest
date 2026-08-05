"use client";

import React from "react";

export interface ScenarioHeaderProps {
  currentStageId: string;
  retryCount: number;
  onQuit: () => void;
  isTamil?: boolean;
}

export const ScenarioHeader: React.FC<ScenarioHeaderProps> = ({
  currentStageId,
  retryCount,
  onQuit,
  isTamil = false,
}) => {
  // Simple step calculation based on stage ID
  const getProgressPercentage = () => {
    switch (currentStageId) {
      case "start":
        return 25;
      case "outcome_loss":
      case "outcome_warning":
      case "outcome_success":
        return 50;
      case "final_summary":
        return 75;
      case "completed":
        return 100;
      default:
        return 30;
    }
  };

  const progressPct = getProgressPercentage();

  return (
    <div className="flex items-center justify-between gap-4 border-b border-white/10 bg-[#121714] px-4 py-3 sm:px-6">
      {/* Quit Exit Button */}
      <button
        onClick={onQuit}
        className="flex h-9 w-9 items-center justify-center rounded-xl bg-white/5 text-gray-300 hover:bg-white/10 hover:text-white transition-all"
        title="Exit Scenario"
      >
        ✕
      </button>

      {/* Progress Bar */}
      <div className="flex-1 max-w-md">
        <div className="flex justify-between text-[11px] font-semibold text-gray-400 mb-1">
          <span>{isTamil ? "காட்சி முன்னேற்றம்" : "Scenario Progress"}</span>
          <span className="text-[#22C55E]">{progressPct}%</span>
        </div>
        <div className="h-2 w-full rounded-full bg-white/10 overflow-hidden">
          <div
            className="h-full bg-[#22C55E] transition-all duration-300"
            style={{ width: `${progressPct}%` }}
          />
        </div>
      </div>

      {/* Retry Counter Badge */}
      {retryCount > 0 ? (
        <div className="flex items-center gap-1.5 rounded-full border border-amber-500/30 bg-amber-500/15 px-3 py-1 text-xs font-semibold text-amber-400">
          <span>🔄</span>
          <span>{isTamil ? `முயற்சி: ${retryCount}` : `Retry #${retryCount}`}</span>
        </div>
      ) : (
        <div className="w-16" />
      )}
    </div>
  );
};
