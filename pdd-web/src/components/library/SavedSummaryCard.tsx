"use client";

import React from "react";
import Link from "next/link";
import { SavedSummaryRecord } from "@/lib/bookmarks/bookmarkService";
import { SCENARIOS_METADATA } from "@/data/seed/scenarios";
import { LAW_CATEGORIES } from "@/data/seed/categories";
import { getLocalizedText, getLocalizedList } from "@/utils/language";

export interface SavedSummaryCardProps {
  record: SavedSummaryRecord;
  onDeleteRequest: (record: SavedSummaryRecord) => void;
  isTamil?: boolean;
  preferredLanguage?: string;
}

export const SavedSummaryCard: React.FC<SavedSummaryCardProps> = ({
  record,
  onDeleteRequest,
  isTamil = false,
  preferredLanguage = isTamil ? "ta" : "en",
}) => {
  const summary = record.summary;
  const titleContent = getLocalizedText(summary.situationEn, summary.situationTa, preferredLanguage);
  const actionItems = getLocalizedList(summary.actionsEn, summary.actionsTa, preferredLanguage);
  const docItems = getLocalizedList(summary.documentsEn, summary.documentsTa, preferredLanguage);

  // Lookup scenario and category metadata for module badge
  const scenarioMeta = SCENARIOS_METADATA.find((s) => s.id === record.scenarioId);
  const category = scenarioMeta
    ? LAW_CATEGORIES.find((c) => c.id === scenarioMeta.categoryId)
    : null;

  const categoryTitleContent = category
    ? getLocalizedText(category.titleEn, category.titleTa, preferredLanguage)
    : null;

  const formattedDate = new Date(record.date).toLocaleDateString(
    preferredLanguage === "ta" ? "ta-IN" : "en-US",
    {
      year: "numeric",
      month: "short",
      day: "numeric",
    }
  );

  return (
    <div className="flex flex-col justify-between rounded-2xl border border-white/10 bg-[#121714] p-5 sm:p-6 shadow-md hover:border-white/20 transition-all duration-200">
      <div>
        {/* Header Badges & Actions */}
        <div className="flex items-start justify-between gap-3 mb-3">
          <div className="space-y-1">
            <div className="flex flex-wrap items-center gap-2">
              <span className="inline-flex items-center gap-1 rounded-lg border border-amber-500/30 bg-amber-500/10 px-2.5 py-0.5 text-[11px] font-bold text-amber-400">
                📚 {preferredLanguage === "ta" ? "சேமிக்கப்பட்ட சுருக்கம்" : "Saved Summary"}
              </span>

              {category && categoryTitleContent && (
                <span className="inline-flex items-center gap-1 rounded-lg border border-white/10 bg-white/5 px-2.5 py-0.5 text-[11px] font-semibold text-gray-300">
                  {category.icon} {categoryTitleContent.primary}
                </span>
              )}
            </div>

            <h3 className="text-base font-extrabold text-white leading-snug pt-1">
              {titleContent.primary}
            </h3>
            {titleContent.secondary && (
              <p className="text-xs text-gray-400 font-normal">
                {titleContent.secondary}
              </p>
            )}
          </div>

          <button
            onClick={() => onDeleteRequest(record)}
            className="flex h-8 w-8 shrink-0 items-center justify-center rounded-xl bg-red-500/10 text-red-400 hover:bg-red-500 hover:text-white transition-all"
            title={preferredLanguage === "ta" ? "புக்மார்க்கை அகற்று" : "Remove Bookmark"}
          >
            🗑️
          </button>
        </div>

        {/* Key Action Steps Preview */}
        <div className="mb-4">
          <h4 className="text-[11px] font-semibold uppercase tracking-wider text-[#22C55E] mb-2">
            {preferredLanguage === "ta" ? "முக்கிய சட்ட அறிவுரைகள்" : "Key Action Steps"}
          </h4>
          <ul className="space-y-1.5">
            {actionItems.map((item, idx) => (
              <li key={idx} className="flex items-start gap-2 text-xs text-gray-200">
                <span className="text-[#22C55E] font-bold">✓</span>
                <div>
                  <span>{item.primary}</span>
                  {item.secondary && (
                    <span className="block text-[11px] text-gray-400 font-normal mt-0.5">
                      {item.secondary}
                    </span>
                  )}
                </div>
              </li>
            ))}
          </ul>
        </div>

        {/* Required Documents / Statutory Citation */}
        {docItems.length > 0 && (
          <div className="mb-4">
            <h4 className="text-[11px] font-semibold uppercase tracking-wider text-blue-400 mb-2">
              {preferredLanguage === "ta" ? "தேவையான ஆதாரங்கள் & சட்டச் சான்றுகள்" : "Required Proof & Statutory Citation"}
            </h4>
            <div className="flex flex-wrap gap-1.5">
              {docItems.map((item, idx) => (
                <div
                  key={idx}
                  className="inline-flex flex-col rounded-md border border-white/10 bg-white/5 px-2.5 py-1 text-[11px] font-medium text-gray-300"
                >
                  <div className="flex items-center gap-1">
                    <span>📄</span>
                    <span>{item.primary}</span>
                  </div>
                  {item.secondary && (
                    <span className="text-[10px] text-gray-400 font-normal pl-4">
                      {item.secondary}
                    </span>
                  )}
                </div>
              ))}
            </div>
          </div>
        )}
      </div>

      {/* Footer Actions: View Summary Button & Date */}
      <div className="mt-4 pt-3 border-t border-white/5 flex items-center justify-between gap-3">
        <span className="text-[11px] text-gray-400 font-medium">
          {preferredLanguage === "ta" ? "தேதி:" : "Saved:"} <span className="text-gray-300 font-semibold">{formattedDate}</span>
        </span>

        <div className="flex items-center gap-2">
          <Link
            href={`/library/summary/${record.scenarioId}`}
            className="inline-flex items-center gap-1.5 rounded-xl border border-[#22C55E]/40 bg-[#22C55E]/10 px-3.5 py-1.5 text-xs font-bold text-[#22C55E] hover:bg-[#22C55E] hover:text-black transition-all"
          >
            <span>{preferredLanguage === "ta" ? "சுருக்கத்தைப் பார்க்க" : "View Summary"}</span>
            <span>→</span>
          </Link>

          <button
            onClick={() => onDeleteRequest(record)}
            className="inline-flex items-center gap-1 rounded-xl border border-red-500/30 bg-red-500/10 px-3 py-1.5 text-xs font-semibold text-red-400 hover:bg-red-500 hover:text-white transition-all"
          >
            <span>🗑️</span>
            <span>{preferredLanguage === "ta" ? "அழி" : "Delete"}</span>
          </button>
        </div>
      </div>
    </div>
  );
};
