"use client";

import React from "react";
import Link from "next/link";
import { LawCategory } from "@/data/seed/categories";
import { getLocalizedText } from "@/utils/language";

export interface CategoryProgressCardProps {
  category: LawCategory;
  completedCount: number;
  totalCount: number;
  percentage: number;
  isTamil?: boolean;
  preferredLanguage?: string;
}

export const CategoryProgressCard: React.FC<CategoryProgressCardProps> = ({
  category,
  completedCount,
  totalCount,
  percentage,
  isTamil = false,
  preferredLanguage = isTamil ? "ta" : "en",
}) => {
  const isCompleted = completedCount >= totalCount;
  const titleContent = getLocalizedText(category.titleEn, category.titleTa, preferredLanguage);

  return (
    <div className="flex flex-col justify-between rounded-2xl border border-white/10 bg-[#121714] p-5 shadow-md hover:border-white/20 transition-all">
      <div>
        {/* Category Header */}
        <div className="flex items-center justify-between gap-3 mb-3">
          <div className="flex items-center gap-3">
            <span className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-white/5 text-xl">
              {category.icon}
            </span>
            <div>
              <h4 className="text-base font-extrabold text-white leading-tight">
                {titleContent.primary}
              </h4>
              {titleContent.secondary && (
                <p className="text-xs text-gray-400 font-normal mt-0.5">
                  {titleContent.secondary}
                </p>
              )}
              <span className="text-[11px] font-semibold text-gray-400 block mt-0.5">
                {preferredLanguage === "ta" ? `${completedCount} / ${totalCount} நிறைவடைந்தது` : `${completedCount} of ${totalCount} Completed`}
              </span>
            </div>
          </div>

          <span
            className={`rounded-full px-2.5 py-0.5 text-[11px] font-bold ${
              isCompleted
                ? "bg-[#22C55E]/15 text-[#22C55E] border border-[#22C55E]/30"
                : "bg-white/10 text-gray-300"
            }`}
          >
            {percentage}%
          </span>
        </div>

        {/* Progress Bar */}
        <div className="mb-4">
          <div className="h-2 w-full rounded-full bg-white/10 overflow-hidden">
            <div
              className={`h-full rounded-full transition-all duration-300 ${
                isCompleted ? "bg-[#22C55E]" : "bg-gradient-to-r from-[#22C55E] to-[#16A34A]"
              }`}
              style={{ width: `${percentage}%` }}
            />
          </div>
        </div>
      </div>

      {/* Continue CTA */}
      <Link
        href={`/learn/${category.id}`}
        className="inline-flex items-center justify-between rounded-xl border border-white/10 bg-white/5 px-3.5 py-2 text-xs font-semibold text-gray-200 hover:border-[#22C55E]/40 hover:text-white transition-all"
      >
        <span>{preferredLanguage === "ta" ? "சட்டத் தொகுதியைப் பார்க்க" : "View Law Module"}</span>
        <span>→</span>
      </Link>
    </div>
  );
};
