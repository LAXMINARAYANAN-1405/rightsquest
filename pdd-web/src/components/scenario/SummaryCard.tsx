"use client";

import React from "react";
import { SummaryData } from "@/lib/scenario/types";
import { BookmarkButton } from "./BookmarkButton";
import { getLocalizedText, getLocalizedList } from "@/utils/language";

export interface SummaryCardProps {
  summary: SummaryData;
  isBookmarked: boolean;
  onToggleBookmark: () => Promise<void>;
  isTamil?: boolean;
  preferredLanguage?: string;
}

export const SummaryCard: React.FC<SummaryCardProps> = ({
  summary,
  isBookmarked,
  onToggleBookmark,
  isTamil = false,
  preferredLanguage = isTamil ? "ta" : "en",
}) => {
  const situationContent = getLocalizedText(summary.situationEn, summary.situationTa, preferredLanguage);
  const actionItems = getLocalizedList(summary.actionsEn, summary.actionsTa, preferredLanguage);
  const docItems = getLocalizedList(summary.documentsEn, summary.documentsTa, preferredLanguage);

  return (
    <div className="rounded-2xl border border-white/10 bg-[#121714] p-5 sm:p-6 mb-6">
      {/* Title & Bookmark Header */}
      <div className="flex flex-wrap items-center justify-between gap-4 border-b border-white/5 pb-4 mb-5">
        <div>
          <h3 className="text-base sm:text-lg font-bold text-white">
            {preferredLanguage === "ta" ? "சட்ட அறிவுரைகள் & வழிகாட்டுதல்" : "Key Action Steps & Legal Advice"}
          </h3>
          <p className="text-xs text-gray-400">
            {situationContent.primary}
          </p>
          {situationContent.secondary && (
            <p className="text-xs text-gray-400 font-normal mt-0.5">
              {situationContent.secondary}
            </p>
          )}
        </div>

        <BookmarkButton
          isBookmarked={isBookmarked}
          onToggleBookmark={onToggleBookmark}
          isTamil={isTamil}
        />
      </div>

      {/* Action Steps Checklist */}
      <div className="mb-6">
        <h4 className="text-xs font-semibold uppercase tracking-wider text-[#22C55E] mb-3">
          {preferredLanguage === "ta" ? "செய்ய வேண்டிய நடவடிக்கைகள்" : "Recommended Action Steps"}
        </h4>
        <ul className="space-y-2.5">
          {actionItems.map((item, idx) => (
            <li key={idx} className="flex items-start gap-2.5 text-xs sm:text-sm text-gray-200">
              <span className="flex h-5 w-5 shrink-0 items-center justify-center rounded-full bg-[#22C55E]/15 text-[10px] text-[#22C55E] font-bold">
                ✓
              </span>
              <div>
                <span>{item.primary}</span>
                {item.secondary && (
                  <span className="block text-xs text-gray-400 font-normal mt-0.5">
                    {item.secondary}
                  </span>
                )}
              </div>
            </li>
          ))}
        </ul>
      </div>

      {/* Required Documents List */}
      <div>
        <h4 className="text-xs font-semibold uppercase tracking-wider text-blue-400 mb-3">
          {preferredLanguage === "ta" ? "தேவையான ஆவணங்கள் & ஆதாரங்கள்" : "Required Documents & Evidence"}
        </h4>
        <div className="flex flex-wrap gap-2">
          {docItems.map((item, idx) => (
            <div
              key={idx}
              className="inline-flex flex-col rounded-lg border border-white/10 bg-white/5 px-3 py-1.5 text-xs font-medium text-gray-300"
            >
              <div className="flex items-center gap-1.5">
                <span>📄</span>
                <span>{item.primary}</span>
              </div>
              {item.secondary && (
                <span className="text-[11px] text-gray-400 font-normal pl-5">
                  {item.secondary}
                </span>
              )}
            </div>
          ))}
        </div>
      </div>
    </div>
  );
};
