"use client";

import React from "react";
import Link from "next/link";
import { LawCategory } from "@/data/seed/categories";
import { ProgressChip } from "./ProgressChip";
import { getLocalizedText } from "@/utils/language";

export interface LawCategoryCardProps {
  category: LawCategory;
  completedCount: number;
  totalCount: number;
  percentage: number;
  preferredLanguage?: string;
}

export const LawCategoryCard: React.FC<LawCategoryCardProps> = ({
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
    <div className="group relative flex flex-col justify-between rounded-2xl border border-white/10 bg-[#121714] p-5 sm:p-6 transition-all duration-300 hover:border-[#22C55E]/50 hover:bg-[#161F1A] hover:shadow-lg hover:shadow-[#22C55E]/10">
      <div>
        {/* Top Header Row: Icon, Titles & Level Badge */}
        <div className="flex items-start justify-between gap-4 mb-4">
          <div className="flex items-center gap-3">
            <div className="flex h-12 w-12 shrink-0 items-center justify-center rounded-2xl bg-gradient-to-br from-[#22C55E]/20 to-[#16A34A]/10 text-2xl border border-[#22C55E]/20 group-hover:scale-105 transition-transform duration-300">
              {category.icon}
            </div>
            <div>
              <h3 className="text-lg font-bold text-white group-hover:text-[#22C55E] transition-colors">
                {titleContent.primary}
              </h3>
              {titleContent.secondary && (
                <p className="text-xs text-gray-400 font-normal mt-0.5">
                  {titleContent.secondary}
                </p>
              )}
            </div>
          </div>

          <ProgressChip
            label={category.level}
            variant="primary"
            size="sm"
          />
        </div>

        {/* Description Text */}
        <div className="text-xs sm:text-sm text-gray-300 leading-relaxed mb-5 space-y-1">
          <p>{descContent.primary}</p>
          {descContent.secondary && (
            <p className="text-xs text-gray-400 font-normal italic border-l-2 border-[#22C55E]/40 pl-2.5 mt-1">
              {descContent.secondary}
            </p>
          )}
        </div>
      </div>

      <div>
        {/* Progress Bar & Details */}
        <div className="mb-4">
          <div className="flex items-center justify-between text-xs text-gray-400 mb-1.5 font-medium">
            <span>
              {isTamil ? `${completedCount} / ${totalCount} காட்சிகள் முடிந்தது` : `${completedCount} of ${totalCount} Scenarios`}
            </span>
            <span className="text-[#22C55E] font-semibold">{percentage}%</span>
          </div>

          <div className="h-2.5 w-full rounded-full bg-white/10 overflow-hidden">
            <div
              className="h-full rounded-full bg-gradient-to-r from-[#22C55E] to-[#16A34A] transition-all duration-500"
              style={{ width: `${percentage}%` }}
            />
          </div>
        </div>

        {/* CTA Button */}
        <Link
          href={`/learn/${category.id}`}
          className="inline-flex w-full items-center justify-center gap-2 rounded-xl bg-white/5 py-3 px-4 text-xs sm:text-sm font-semibold text-white border border-white/10 group-hover:bg-[#22C55E] group-hover:text-black group-hover:border-[#22C55E] transition-all duration-300"
        >
          <span>
            {percentage > 0
              ? isTamil ? "கற்றலைத் தொடரவும்" : "Continue Module"
              : isTamil ? "தொகுதியைத் தொடங்கவும்" : "Explore Module"}
          </span>
          <span className="text-base group-hover:translate-x-1 transition-transform duration-200">
            →
          </span>
        </Link>
      </div>
    </div>
  );
};
