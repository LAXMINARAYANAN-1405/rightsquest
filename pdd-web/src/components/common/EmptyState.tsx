"use client";

import React from "react";

export interface EmptyStateProps {
  titleEn: string;
  titleTa: string;
  descriptionEn: string;
  descriptionTa: string;
  icon?: string;
  actionButton?: React.ReactNode;
  isTamil?: boolean;
}

export const EmptyState: React.FC<EmptyStateProps> = ({
  titleEn,
  titleTa,
  descriptionEn,
  descriptionTa,
  icon = "🔍",
  actionButton,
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
      {actionButton && <div className="mt-4">{actionButton}</div>}
    </div>
  );
};
