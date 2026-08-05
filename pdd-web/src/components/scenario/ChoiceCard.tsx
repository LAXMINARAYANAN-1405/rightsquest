"use client";

import React from "react";
import { Choice } from "@/lib/scenario/types";
import { getLocalizedText } from "@/utils/language";

export interface ChoiceCardProps {
  choice: Choice;
  isSelected: boolean;
  isExplored: boolean;
  onSelect: () => void;
  isTamil?: boolean;
  preferredLanguage?: string;
}

export const ChoiceCard: React.FC<ChoiceCardProps> = ({
  choice,
  isSelected,
  isExplored,
  onSelect,
  isTamil = false,
  preferredLanguage = isTamil ? "ta" : "en",
}) => {
  const content = getLocalizedText(choice.textEn, choice.textTa, preferredLanguage);

  return (
    <button
      onClick={onSelect}
      className={`group relative flex w-full items-start gap-4 rounded-xl border p-4 sm:p-5 text-left transition-all duration-200 ${
        isSelected
          ? "border-[#22C55E] bg-[#22C55E]/15 shadow-md shadow-[#22C55E]/10"
          : isExplored
          ? "border-white/10 bg-black/40 opacity-50"
          : "border-white/10 bg-[#121714] hover:border-white/30 hover:bg-[#161F1A]"
      }`}
    >
      {/* Radio Indicator */}
      <div
        className={`flex h-6 w-6 shrink-0 items-center justify-center rounded-full border text-xs font-bold transition-all ${
          isSelected
            ? "border-[#22C55E] bg-[#22C55E] text-black"
            : isExplored
            ? "border-red-500/50 bg-red-500/10 text-red-400"
            : "border-gray-500 bg-transparent text-gray-400 group-hover:border-white"
        }`}
      >
        {isSelected ? "✓" : isExplored ? "✗" : choice.localChoiceId.toUpperCase()}
      </div>

      {/* Choice Text */}
      <div className="flex-1">
        <p
          className={`text-sm font-semibold leading-relaxed ${
            isSelected ? "text-white" : isExplored ? "line-through text-gray-400" : "text-gray-200"
          }`}
        >
          {content.primary}
        </p>

        {content.secondary && (
          <p className="text-xs text-gray-400 font-normal mt-0.5">
            {content.secondary}
          </p>
        )}

        {isExplored && (
          <span className="mt-1 inline-block text-[11px] font-medium text-red-400 italic">
            {preferredLanguage === "ta" ? "முந்தைய தவறான தேர்வு" : "Previously explored choice"}
          </span>
        )}
      </div>
    </button>
  );
};
