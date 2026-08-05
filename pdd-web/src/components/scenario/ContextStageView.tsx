"use client";

import React from "react";
import { ScenarioStage } from "@/lib/scenario/types";
import { ChoiceCard } from "./ChoiceCard";
import { getLocalizedText } from "@/utils/language";

export interface ContextStageViewProps {
  stage: ScenarioStage;
  selectedChoiceId: string | null;
  exploredChoiceIds: string[];
  onSelectChoice: (choiceId: string) => void;
  onSubmitAnswer: () => void;
  isTamil?: boolean;
  preferredLanguage?: string;
}

export const ContextStageView: React.FC<ContextStageViewProps> = ({
  stage,
  selectedChoiceId,
  exploredChoiceIds,
  onSelectChoice,
  onSubmitAnswer,
  isTamil = false,
  preferredLanguage = isTamil ? "ta" : "en",
}) => {
  const titleContent = getLocalizedText(stage.titleEn, stage.titleTa, preferredLanguage);
  const textContent = getLocalizedText(stage.textEn, stage.textTa, preferredLanguage);

  return (
    <div className="space-y-6">
      {/* Context Dilemma Card */}
      <div className="rounded-2xl border border-white/10 bg-[#121714] p-5 sm:p-6 shadow-lg">
        <div className="flex items-center gap-2 text-xs font-bold uppercase tracking-wider text-[#22C55E] mb-2">
          <span>⚖️</span>
          <span>{preferredLanguage === "ta" ? "சட்ட நிலைமை" : "Legal Dilemma"}</span>
        </div>
        <h2 className="text-lg sm:text-xl font-extrabold text-white leading-snug mb-3">
          {titleContent.primary}
          {titleContent.secondary && (
            <span className="block text-sm text-gray-400 font-medium mt-1">
              {titleContent.secondary}
            </span>
          )}
        </h2>
        <div className="text-sm sm:text-base text-gray-200 leading-relaxed space-y-1">
          <p>{textContent.primary}</p>
          {textContent.secondary && (
            <p className="text-sm text-gray-400 font-normal">
              {textContent.secondary}
            </p>
          )}
        </div>
      </div>

      {/* Choice Options List */}
      <div>
        <h3 className="text-xs font-semibold uppercase tracking-wider text-gray-400 mb-3 px-1">
          {preferredLanguage === "ta" ? "உங்கள் முடிவு என்ன?" : "What would you do?"}
        </h3>
        <div className="space-y-3">
          {stage.choices.map((choice) => (
            <ChoiceCard
              key={choice.localChoiceId}
              choice={choice}
              isSelected={selectedChoiceId === choice.localChoiceId}
              isExplored={exploredChoiceIds.includes(choice.localChoiceId)}
              onSelect={() => onSelectChoice(choice.localChoiceId)}
              isTamil={isTamil}
              preferredLanguage={preferredLanguage}
            />
          ))}
        </div>
      </div>

      {/* Primary Submit Button */}
      <div className="pt-2">
        <button
          onClick={onSubmitAnswer}
          disabled={!selectedChoiceId}
          className={`w-full rounded-xl py-3.5 px-6 text-sm font-bold transition-all ${
            selectedChoiceId
              ? "bg-[#22C55E] text-black shadow-lg shadow-[#22C55E]/20 hover:bg-[#16A34A]"
              : "bg-white/10 text-gray-400 cursor-not-allowed"
          }`}
        >
          {preferredLanguage === "ta" ? "பதிலை சமர்ப்பிக்கவும்" : "Submit Answer"}
        </button>
      </div>
    </div>
  );
};
