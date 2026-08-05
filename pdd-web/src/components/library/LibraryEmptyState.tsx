"use client";

import React from "react";

export interface LibraryEmptyStateProps {
  titleEn: string;
  titleTa: string;
  descriptionEn: string;
  descriptionTa: string;
  icon?: string;
  onClearFilters?: () => void;
  isTamil?: boolean;
}

export const LibraryEmptyState: React.FC<LibraryEmptyStateProps> = ({
  titleEn,
  titleTa,
  descriptionEn,
  descriptionTa,
  icon = "🔍",
  onClearFilters,
  isTamil = false,
}) => {
  return (
    <div className="rounded-2xl border border-white/10 bg-[#121714] p-10 text-center my-6">
      <div className="text-4xl mb-3">{icon}</div>
      <h3 className="text-lg font-bold text-white mb-1">
        {isTamil ? titleTa : titleEn}
      </h3>
      <p className="text-xs sm:text-sm text-gray-400 max-w-md mx-auto mb-4 leading-relaxed">
        {isTamil ? descriptionTa : descriptionEn}
      </p>
      {onClearFilters && (
        <button
          onClick={onClearFilters}
          className="inline-flex items-center gap-2 rounded-xl bg-[#22C55E] px-4 py-2 text-xs font-bold text-black hover:bg-[#16A34A] transition-all"
        >
          <span>{isTamil ? "தேடலைத் துடைக்க" : "Clear Filters"}</span>
        </button>
      )}
    </div>
  );
};
