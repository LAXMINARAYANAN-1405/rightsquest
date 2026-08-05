"use client";

import React from "react";
import { LawCategory } from "@/data/seed/categories";
import { CompletionBadge } from "./CompletionBadge";
import { getLocalizedText } from "@/utils/language";

export interface HeroBannerProps {
  category: LawCategory;
  completedCount: number;
  totalCount: number;
  percentage: number;
  preferredLanguage?: string;
}

export const HeroBanner: React.FC<HeroBannerProps> = ({
  category,
  completedCount,
  totalCount,
  percentage,
  preferredLanguage = "en",
}) => {
  const isTamil = preferredLanguage === "ta";
  const titleContent = getLocalizedText(category.titleEn, category.titleTa, preferredLanguage);
  const descContent = getLocalizedText(category.descriptionEn, category.descriptionTa, preferredLanguage);

  return (
    <div className="relative overflow-hidden rounded-2xl border border-white/10 bg-gradient-to-br from-[#121714] via-[#161F1A] to-[#0D120F] p-6 sm:p-8 shadow-xl">
      {/* Background Subtle Radial Glow */}
      <div className="pointer-events-none absolute -right-10 -top-10 h-48 w-48 rounded-full bg-[#22C55E]/10 blur-3xl" />

      <div className="relative z-10 flex flex-col md:flex-row md:items-center justify-between gap-6">
        <div className="flex items-start gap-4">
          <div className="flex h-16 w-16 shrink-0 items-center justify-center rounded-2xl bg-gradient-to-br from-[#22C55E]/20 to-[#16A34A]/10 text-3xl border border-[#22C55E]/30 shadow-inner">
            {category.icon}
          </div>

          <div>
            <div className="flex flex-wrap items-center gap-3 mb-1">
              <h1 className="text-2xl sm:text-3xl font-extrabold text-white">
                {titleContent.primary}
              </h1>
              <CompletionBadge
                completedCount={completedCount}
                totalCount={totalCount}
                percentage={percentage}
                isTamil={isTamil}
              />
            </div>

            {titleContent.secondary && (
              <h2 className="text-sm sm:text-base font-semibold text-[#22C55E] mb-3">
                {titleContent.secondary}
              </h2>
            )}

            <p className="text-xs sm:text-sm text-gray-300 max-w-2xl leading-relaxed">
              {descContent.primary}
            </p>

            {descContent.secondary && (
              <p className="text-xs text-gray-400 mt-2 italic border-l-2 border-[#22C55E]/40 pl-3">
                {descContent.secondary}
              </p>
            )}
          </div>
        </div>

        {/* Progress Card Column */}
        <div className="shrink-0 w-full md:w-64 rounded-xl border border-white/10 bg-black/30 p-4">
          <div className="flex items-center justify-between text-xs text-gray-300 font-semibold mb-2">
            <span>{isTamil ? "தொகுதி முன்னேற்றம்" : "Module Progress"}</span>
            <span className="text-[#22C55E] font-bold">{percentage}%</span>
          </div>

          <div className="h-2.5 w-full rounded-full bg-white/10 overflow-hidden mb-2">
            <div
              className="h-full rounded-full bg-gradient-to-r from-[#22C55E] to-[#16A34A] transition-all duration-500"
              style={{ width: `${percentage}%` }}
            />
          </div>

          <p className="text-[11px] text-gray-400 text-center">
            {completedCount >= totalCount
              ? isTamil ? "அனைத்து காட்சிகளும் முடிந்தது! 🎉" : "All scenarios completed! 🎉"
              : isTamil ? `${totalCount - completedCount} காட்சிகள் மீதம் உள்ளன` : `${totalCount - completedCount} scenarios remaining`}
          </p>
        </div>
      </div>
    </div>
  );
};
