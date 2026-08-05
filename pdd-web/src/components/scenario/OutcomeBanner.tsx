"use client";

import React from "react";
import { OutcomeType } from "@/lib/scenario/types";

export interface OutcomeBannerProps {
  outcomeType: OutcomeType;
  title: string;
}

export const OutcomeBanner: React.FC<OutcomeBannerProps> = ({
  outcomeType,
  title,
}) => {
  const getBannerStyles = () => {
    switch (outcomeType) {
      case "SUCCESS":
        return {
          bg: "bg-[#2ECC71]/15",
          border: "border-[#2ECC71]",
          text: "text-[#2ECC71]",
          icon: "✅",
        };
      case "LOSS":
        return {
          bg: "bg-[#E74C3C]/15",
          border: "border-[#E74C3C]",
          text: "text-[#E74C3C]",
          icon: "❌",
        };
      case "WARNING":
      default:
        return {
          bg: "bg-[#F39C12]/15",
          border: "border-[#F39C12]",
          text: "text-[#F39C12]",
          icon: "⚠️",
        };
    }
  };

  const style = getBannerStyles();

  return (
    <div
      className={`flex items-center gap-3 rounded-xl border-2 p-4 sm:p-5 ${style.bg} ${style.border} mb-6`}
    >
      <span className="text-2xl">{style.icon}</span>
      <div>
        <h3 className={`text-base sm:text-lg font-extrabold ${style.text}`}>
          {title}
        </h3>
      </div>
    </div>
  );
};
