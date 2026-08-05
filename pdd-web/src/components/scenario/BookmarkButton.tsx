"use client";

import React, { useState } from "react";

export interface BookmarkButtonProps {
  isBookmarked: boolean;
  onToggleBookmark: () => Promise<void>;
  isTamil?: boolean;
}

export const BookmarkButton: React.FC<BookmarkButtonProps> = ({
  isBookmarked,
  onToggleBookmark,
  isTamil = false,
}) => {
  const [isSaving, setIsSaving] = useState(false);

  const handleClick = async () => {
    if (isSaving) return;
    setIsSaving(true);
    try {
      await onToggleBookmark();
    } finally {
      setIsSaving(false);
    }
  };

  return (
    <button
      onClick={handleClick}
      disabled={isSaving}
      className={`inline-flex items-center justify-center gap-2 rounded-xl border px-4 py-2.5 text-xs sm:text-sm font-semibold transition-all duration-200 ${
        isBookmarked
          ? "border-[#22C55E] bg-[#22C55E]/20 text-[#22C55E]"
          : "border-white/20 bg-white/5 text-white hover:border-[#22C55E]/50 hover:bg-[#22C55E]/10"
      }`}
    >
      <span>{isBookmarked ? "✓" : "⭐"}</span>
      <span>
        {isBookmarked
          ? isTamil
            ? "சேமிக்கப்பட்டது"
            : "Saved"
          : isTamil
            ? "சுருக்கத்தைச் சேமிக்க"
            : "Save Summary"}
      </span>
    </button>
  );
};
