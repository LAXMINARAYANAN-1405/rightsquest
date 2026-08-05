"use client";

import React from "react";

export interface ProgressChipProps {
  label: string;
  variant?: "success" | "warning" | "info" | "neutral" | "primary";
  icon?: string;
  size?: "sm" | "md";
  className?: string;
}

export const ProgressChip: React.FC<ProgressChipProps> = ({
  label,
  variant = "primary",
  icon,
  size = "md",
  className = "",
}) => {
  const getVariantStyles = () => {
    switch (variant) {
      case "success":
        return "bg-[#2ECC71]/15 text-[#2ECC71] border-[#2ECC71]/30";
      case "warning":
        return "bg-[#F39C12]/15 text-[#F39C12] border-[#F39C12]/30";
      case "info":
        return "bg-blue-500/15 text-blue-400 border-blue-500/30";
      case "neutral":
        return "bg-gray-500/15 text-gray-300 border-gray-500/30";
      case "primary":
      default:
        return "bg-[#22C55E]/15 text-[#22C55E] border-[#22C55E]/30";
    }
  };

  const getSizeStyles = () => {
    return size === "sm"
      ? "text-xs px-2.5 py-0.5"
      : "text-xs font-semibold px-3 py-1";
  };

  return (
    <span
      className={`inline-flex items-center gap-1.5 rounded-full border ${getVariantStyles()} ${getSizeStyles()} ${className}`}
    >
      {icon && <span>{icon}</span>}
      <span>{label}</span>
    </span>
  );
};
