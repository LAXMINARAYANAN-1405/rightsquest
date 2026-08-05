"use client";

import React from "react";
import Link from "next/link";
import { ScenarioMetadata } from "@/data/seed/scenarios";
import { getLocalizedText } from "@/utils/language";

export interface ScenarioCardProps {
  scenario: ScenarioMetadata;
  isCompleted: boolean;
  isUnlocked: boolean;
  preferredLanguage?: string;
}

export const ScenarioCard: React.FC<ScenarioCardProps> = ({
  scenario,
  isCompleted,
  isUnlocked,
  preferredLanguage = "en",
}) => {
  const isTamil = preferredLanguage === "ta";
  const titleContent = getLocalizedText(scenario.titleEn, scenario.titleTa, preferredLanguage);
  const descContent = getLocalizedText(scenario.descriptionEn, scenario.descriptionTa, preferredLanguage);

  const getStatusBadge = () => {
    if (isCompleted) {
      return (
        <span className="inline-flex items-center gap-1 text-xs font-semibold px-2.5 py-1 rounded-full bg-[#2ECC71]/15 text-[#2ECC71] border border-[#2ECC71]/30">
          <span>✅</span>
          <span>{isTamil ? "முடிந்தது" : "Completed"}</span>
        </span>
      );
    }
    if (isUnlocked) {
      return (
        <span className="inline-flex items-center gap-1 text-xs font-semibold px-2.5 py-1 rounded-full bg-blue-500/15 text-blue-400 border border-blue-500/30">
          <span>▶️</span>
          <span>{isTamil ? "கிடைக்கிறது" : "Unlocked"}</span>
        </span>
      );
    }
    return (
      <span className="inline-flex items-center gap-1 text-xs font-semibold px-2.5 py-1 rounded-full bg-gray-500/15 text-gray-400 border border-gray-500/30">
        <span>🔒</span>
        <span>{isTamil ? "பூட்டப்பட்டது" : "Locked"}</span>
      </span>
    );
  };

  const CardContent = (
    <div
      className={`relative flex flex-col justify-between rounded-xl border p-4 sm:p-5 transition-all duration-300 ${
        isCompleted
          ? "border-[#2ECC71]/30 bg-[#121714] hover:border-[#2ECC71]/60"
          : isUnlocked
          ? "border-white/10 bg-[#121714] hover:border-[#22C55E]/50 hover:bg-[#161F1A]"
          : "border-white/5 bg-[#0D120F]/60 opacity-60 cursor-not-allowed"
      }`}
    >
      <div>
        {/* Top Header Row */}
        <div className="flex items-start justify-between gap-3 mb-3">
          <div className="flex items-center gap-2">
            <span className="flex h-7 w-7 items-center justify-center rounded-lg bg-white/5 text-xs font-bold text-gray-300 border border-white/10">
              #{scenario.orderIndex}
            </span>
            <h4 className="text-base font-bold text-white leading-tight">
              {titleContent.primary}
            </h4>
          </div>
          {getStatusBadge()}
        </div>

        {titleContent.secondary && (
          <p className="text-xs text-gray-400 font-medium mb-2 pl-9">
            {titleContent.secondary}
          </p>
        )}

        <div className="text-xs text-gray-300 leading-relaxed mb-4 pl-9 space-y-1">
          <p>{descContent.primary}</p>
          {descContent.secondary && (
            <p className="text-xs text-gray-400 italic mt-0.5">
              {descContent.secondary}
            </p>
          )}
        </div>
      </div>

      {/* Footer Info Row */}
      <div className="flex items-center justify-between border-t border-white/5 pt-3 mt-2 text-xs text-gray-400 pl-9">
        <div className="flex items-center gap-4">
          <span>⏱️ {scenario.estimatedTime}</span>
          <span className="text-[#22C55E] font-semibold">⚡ +{scenario.xpReward} XP</span>
        </div>

        <div>
          {isUnlocked ? (
            <span className="inline-flex items-center gap-1 font-semibold text-[#22C55E] group-hover:underline">
              {isCompleted
                ? isTamil ? "மீண்டும் பார்க்க" : "Review"
                : isTamil ? "தொடங்க" : "Play Now"
              }
              <span>→</span>
            </span>
          ) : (
            <span className="text-gray-500 font-medium italic">
              {isTamil ? "முந்தைய காட்சியை முடிக்கவும்" : "Complete previous"}
            </span>
          )}
        </div>
      </div>
    </div>
  );

  if (isUnlocked) {
    return (
      <Link href={`/scenario/${scenario.id}`} className="group block">
        {CardContent}
      </Link>
    );
  }

  return <div>{CardContent}</div>;
};
