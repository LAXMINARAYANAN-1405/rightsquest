"use client";

import React from "react";
import Link from "next/link";
import { LAW_CATEGORIES } from "@/data/seed/categories";
import { SCENARIOS_METADATA } from "@/data/seed/scenarios";
import { getLocalizedText } from "@/utils/language";

export interface ContinueLearningCardProps {
  completedIds: string[];
  isTamil?: boolean;
  preferredLanguage?: string;
}

export function getContinueLearningData(completedIds: string[]) {
  // Find first category that has incomplete scenarios
  for (const category of LAW_CATEGORIES) {
    const categoryScenarios = SCENARIOS_METADATA.filter(
      (s) => s.categoryId === category.id
    ).sort((a, b) => a.orderIndex - b.orderIndex);

    const incompleteScenarios = categoryScenarios.filter(
      (s) => !completedIds.includes(s.id)
    );

    if (incompleteScenarios.length > 0) {
      const completedCount = categoryScenarios.length - incompleteScenarios.length;
      const totalCount = categoryScenarios.length;
      const percentage = Math.round((completedCount / totalCount) * 100);

      return {
        category,
        nextScenario: incompleteScenarios[0],
        completedCount,
        totalCount,
        percentage,
        isAllCompleted: false,
      };
    }
  }

  // Fallback if all 20 scenarios are completed
  const firstCategory = LAW_CATEGORIES[0];
  const firstCategoryScenarios = SCENARIOS_METADATA.filter(
    (s) => s.categoryId === firstCategory.id
  ).sort((a, b) => a.orderIndex - b.orderIndex);

  return {
    category: firstCategory,
    nextScenario: firstCategoryScenarios[0],
    completedCount: firstCategoryScenarios.length,
    totalCount: firstCategoryScenarios.length,
    percentage: 100,
    isAllCompleted: true,
  };
}

export const ContinueLearningCard: React.FC<ContinueLearningCardProps> = ({
  completedIds,
  isTamil = false,
  preferredLanguage = isTamil ? "ta" : "en",
}) => {
  const {
    category,
    nextScenario,
    completedCount,
    totalCount,
    percentage,
    isAllCompleted,
  } = getContinueLearningData(completedIds);

  const categoryTitleContent = getLocalizedText(category.titleEn, category.titleTa, preferredLanguage);
  const scenarioTitleContent = getLocalizedText(nextScenario.titleEn, nextScenario.titleTa, preferredLanguage);
  const scenarioDescContent = getLocalizedText(nextScenario.descriptionEn, nextScenario.descriptionTa, preferredLanguage);

  return (
    <div className="rounded-2xl border border-[#22C55E]/30 bg-[#121714] p-6 shadow-xl relative overflow-hidden space-y-5">
      {/* Glow highlight */}
      <div className="absolute top-0 right-0 h-32 w-32 bg-[#22C55E]/10 rounded-full blur-3xl pointer-events-none" />

      {/* Header Badge */}
      <div className="flex items-center justify-between gap-4">
        <div className="flex items-center gap-2">
          <span className="flex h-2 w-2 rounded-full bg-[#22C55E] animate-pulse" />
          <h3 className="text-xs font-extrabold uppercase tracking-wider text-[#22C55E]">
            {isTamil ? "தொடர்ந்து கற்க" : "Continue Learning"}
          </h3>
        </div>

        <span className="rounded-md border border-white/10 bg-white/5 px-2.5 py-1 text-[11px] font-semibold text-gray-300">
          {category.level}
        </span>
      </div>

      {/* Current Module Info */}
      <div className="flex items-start gap-4">
        <div className="flex h-12 w-12 shrink-0 items-center justify-center rounded-2xl bg-[#22C55E]/20 text-2xl border border-[#22C55E]/30 shadow-inner">
          {category.icon}
        </div>

        <div className="space-y-1">
          <span className="text-[11px] font-semibold text-gray-400 block uppercase tracking-wide">
            {isTamil ? "தற்போதைய சட்டத் தொகுதி" : "Current Module"}
          </span>
          <h4 className="text-lg font-extrabold text-white">
            {categoryTitleContent.primary}
          </h4>
          {categoryTitleContent.secondary && (
            <p className="text-xs text-gray-400 font-normal">
              {categoryTitleContent.secondary}
            </p>
          )}
        </div>
      </div>

      {/* Next Scenario Preview Box with Duration & XP Reward */}
      <div className="rounded-xl border border-white/10 bg-black/40 p-4 space-y-2">
        <div className="flex items-center justify-between text-xs">
          <span className="font-semibold text-gray-400">
            {isTamil ? `அடுத்த காட்சி #${nextScenario.orderIndex}` : `Next Scenario #${nextScenario.orderIndex}`}
          </span>
          <div className="flex items-center gap-3">
            <span className="text-gray-300 font-medium">⏱️ {nextScenario.estimatedTime}</span>
            <span className="text-[#22C55E] font-bold">⚡ +{nextScenario.xpReward || 100} XP</span>
          </div>
        </div>

        <h5 className="text-sm font-bold text-white">
          {scenarioTitleContent.primary}
        </h5>
        {scenarioTitleContent.secondary && (
          <p className="text-xs text-gray-400 font-normal">
            {scenarioTitleContent.secondary}
          </p>
        )}

        <div className="text-xs text-gray-300 space-y-0.5">
          <p>{scenarioDescContent.primary}</p>
          {scenarioDescContent.secondary && (
            <p className="text-xs text-gray-400 italic">
              {scenarioDescContent.secondary}
            </p>
          )}
        </div>
      </div>

      {/* Progress Bar within Current Module */}
      <div className="space-y-2">
        <div className="flex items-center justify-between text-xs text-gray-300 font-medium">
          <span>{isTamil ? "தொகுதி முன்னேற்றம்" : "Current Module Progress"}</span>
          <span className="font-bold text-[#22C55E]">
            {completedCount} / {totalCount} ({percentage}%)
          </span>
        </div>

        <div className="h-2 w-full overflow-hidden rounded-full bg-white/10">
          <div
            className="h-full rounded-full bg-[#22C55E] transition-all duration-500"
            style={{ width: `${percentage}%` }}
          />
        </div>
      </div>

      {/* Continue Learning CTA Button */}
      <Link
        href={isAllCompleted ? `/learn/${category.id}` : `/scenario/${nextScenario.id}`}
        className="flex w-full items-center justify-center gap-2 rounded-xl bg-[#22C55E] py-3.5 px-6 text-sm font-bold text-black shadow-lg shadow-[#22C55E]/20 hover:bg-[#16A34A] transition-all"
      >
        <span>
          {isAllCompleted
            ? isTamil
              ? "தொகுதிகளை மீண்டும் பார்க்க →"
              : "Review Learning Modules →"
            : isTamil
              ? "தொடர்ந்து கற்க →"
              : "Continue Learning →"}
        </span>
      </Link>
    </div>
  );
};
