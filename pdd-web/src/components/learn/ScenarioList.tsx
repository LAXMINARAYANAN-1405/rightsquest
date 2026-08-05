"use client";

import React from "react";
import Link from "next/link";
import { ScenarioMetadata } from "@/data/seed/scenarios";
import { ScenarioCard } from "@/components/cards/ScenarioCard";

export interface ScenarioListProps {
  scenarios: ScenarioMetadata[];
  completedScenarioIds: string[];
  preferredLanguage?: string;
}

export const ScenarioList: React.FC<ScenarioListProps> = ({
  scenarios,
  completedScenarioIds,
  preferredLanguage = "en",
}) => {
  const isTamil = preferredLanguage === "ta";

  // Sort scenarios by order index
  const sortedScenarios = [...scenarios].sort((a, b) => a.orderIndex - b.orderIndex);

  // Compute unlock status sequentially
  const scenariosWithStatus = sortedScenarios.map((scenario, index) => {
    const isCompleted = completedScenarioIds.includes(scenario.id);

    // First scenario is always unlocked
    // Subsequent scenario unlocked if previous is completed OR if current is completed
    const isUnlocked =
      index === 0 ||
      isCompleted ||
      completedScenarioIds.includes(sortedScenarios[index - 1]?.id);

    return {
      scenario,
      isCompleted,
      isUnlocked,
    };
  });

  // Find next playable scenario
  const nextPlayable = scenariosWithStatus.find((item) => item.isUnlocked && !item.isCompleted);

  return (
    <div className="rounded-2xl border border-white/10 bg-[#121714] p-5 sm:p-6">
      {/* Header */}
      <div className="flex items-center justify-between border-b border-white/5 pb-4 mb-6">
        <div className="flex items-center gap-3">
          <span className="flex h-9 w-9 items-center justify-center rounded-xl bg-blue-500/15 text-lg text-blue-400">
            🎯
          </span>
          <div>
            <h3 className="text-base sm:text-lg font-bold text-white">
              {isTamil ? "சட்டக் காட்சிகள்" : "Interactive Legal Scenarios"}
            </h3>
            <p className="text-xs text-gray-400">
              {isTamil
                ? "வரிசையான சட்ட முடிவுகளை எடுத்து விழிப்புணர்வைப் பெறுங்கள்."
                : "Explore real-world branching scenarios to test your rights knowledge."}
            </p>
          </div>
        </div>

        {nextPlayable && (
          <Link
            href={`/scenario/${nextPlayable.scenario.id}`}
            className="hidden sm:inline-flex items-center gap-2 rounded-xl bg-[#22C55E] px-4 py-2 text-xs font-bold text-black shadow-lg shadow-[#22C55E]/20 hover:bg-[#16A34A] transition-all"
          >
            <span>{isTamil ? "அடுத்த காட்சிக்குச் செல்ல" : "Continue Learning"}</span>
            <span>→</span>
          </Link>
        )}
      </div>

      {/* Scenarios Cards Grid */}
      <div className="space-y-4 mb-6">
        {scenariosWithStatus.map(({ scenario, isCompleted, isUnlocked }) => (
          <ScenarioCard
            key={scenario.id}
            scenario={scenario}
            isCompleted={isCompleted}
            isUnlocked={isUnlocked}
            preferredLanguage={preferredLanguage}
          />
        ))}
      </div>

      {/* Bottom Sticky Action Bar / CTA */}
      {nextPlayable && (
        <div className="pt-2 text-center">
          <Link
            href={`/scenario/${nextPlayable.scenario.id}`}
            className="inline-flex w-full items-center justify-center gap-2 rounded-xl bg-[#22C55E] py-3.5 px-6 text-sm font-bold text-black shadow-lg shadow-[#22C55E]/20 hover:bg-[#16A34A] transition-all"
          >
            <span>
              {isTamil
                ? `தொடரவும்: ${nextPlayable.scenario.titleTa}`
                : `Continue: ${nextPlayable.scenario.titleEn}`}
            </span>
            <span>→</span>
          </Link>
        </div>
      )}
    </div>
  );
};
