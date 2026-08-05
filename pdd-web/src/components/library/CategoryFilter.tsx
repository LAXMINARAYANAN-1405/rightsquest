"use client";

import React from "react";

export interface CategoryOption {
  id: string; // e.g. "all", "rent-law", "wage-law", "consumer-protection-act", "posh-act"
  labelEn: string;
  labelTa: string;
}

export const CATEGORY_OPTIONS: CategoryOption[] = [
  { id: "all", labelEn: "All Categories", labelTa: "அனைத்தும்" },
  { id: "rent-law", labelEn: "Rent & Tenancy", labelTa: "வாடகை & குத்தகை" },
  { id: "wage-law", labelEn: "Wage & Salary", labelTa: "ஊதியம் & சம்பளம்" },
  { id: "consumer-protection-act", labelEn: "Consumer Protection", labelTa: "நுகர்வோர் பாதுகாப்பு" },
  { id: "posh-act", labelEn: "POSH Act", labelTa: "POSH சட்டம்" },
];

export interface CategoryFilterProps {
  selectedCategory: string;
  onSelectCategory: (categoryId: string) => void;
  isTamil?: boolean;
}

export const CategoryFilter: React.FC<CategoryFilterProps> = ({
  selectedCategory,
  onSelectCategory,
  isTamil = false,
}) => {
  return (
    <div className="flex items-center gap-2 overflow-x-auto pb-2 scrollbar-none">
      {CATEGORY_OPTIONS.map((cat) => {
        const isActive = selectedCategory === cat.id;
        return (
          <button
            key={cat.id}
            onClick={() => onSelectCategory(cat.id)}
            className={`shrink-0 rounded-xl border px-3.5 py-1.5 text-xs font-semibold transition-all duration-200 ${
              isActive
                ? "border-[#22C55E] bg-[#22C55E] text-black shadow-md shadow-[#22C55E]/20"
                : "border-white/10 bg-[#121714] text-gray-300 hover:border-white/20 hover:text-white"
            }`}
          >
            {isTamil ? cat.labelTa : cat.labelEn}
          </button>
        );
      })}
    </div>
  );
};
