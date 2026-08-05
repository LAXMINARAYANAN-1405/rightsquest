"use client";

import React from "react";

export interface LibrarySearchBarProps {
  value: string;
  onChange: (value: string) => void;
  placeholderEn?: string;
  placeholderTa?: string;
  isTamil?: boolean;
}

export const LibrarySearchBar: React.FC<LibrarySearchBarProps> = ({
  value,
  onChange,
  placeholderEn = "Search legal facts, acts, or keywords...",
  placeholderTa = "சட்ட விதிகள் அல்லது தலைப்புகளைத் தேடுங்கள்...",
  isTamil = false,
}) => {
  return (
    <div className="relative w-full max-w-xl">
      <input
        type="text"
        value={value}
        onChange={(e) => onChange(e.target.value)}
        placeholder={isTamil ? placeholderTa : placeholderEn}
        className="w-full rounded-2xl border border-white/10 bg-[#121714] py-3.5 pl-11 pr-10 text-xs sm:text-sm text-white placeholder-gray-400 focus:border-[#22C55E] focus:outline-none focus:ring-1 focus:ring-[#22C55E] transition-all"
      />
      <span className="absolute left-4 top-3.5 text-base text-gray-400">🔍</span>
      {value && (
        <button
          onClick={() => onChange("")}
          className="absolute right-3.5 top-3.5 flex h-5 w-5 items-center justify-center rounded-full bg-white/10 text-xs text-gray-400 hover:bg-white/20 hover:text-white transition-all"
        >
          ✕
        </button>
      )}
    </div>
  );
};
