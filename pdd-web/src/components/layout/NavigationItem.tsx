"use client";

import React from "react";
import Link from "next/link";
import { NavigationItemConfig } from "@/data/navigation";

interface NavigationItemProps {
  item: NavigationItemConfig;
  isActive: boolean;
  variant?: "sidebar" | "bottomNav";
}

export const NavigationItem: React.FC<NavigationItemProps> = ({
  item,
  isActive,
  variant = "sidebar",
}) => {
  const Icon = item.icon;

  if (variant === "bottomNav") {
    return (
      <Link
        href={item.href}
        className={`flex flex-1 flex-col items-center justify-center py-1.5 px-2 transition-colors ${
          isActive
            ? "text-[#22C55E] font-semibold"
            : "text-[#6B7280] dark:text-[#9CA3AF] hover:text-[#111111] dark:hover:text-white"
        }`}
      >
        <Icon className={`h-5 w-5 mb-0.5 ${isActive ? "text-[#22C55E]" : ""}`} />
        <span className="text-[11px] leading-tight font-medium">{item.label}</span>
      </Link>
    );
  }

  // Sidebar variant (Desktop)
  return (
    <Link
      href={item.href}
      className={`group relative flex items-center gap-3.5 rounded-xl px-4 py-3 text-sm font-medium transition-all ${
        isActive
          ? "bg-[#22C55E]/10 text-[#22C55E] font-semibold"
          : "text-[#6B7280] dark:text-[#9CA3AF] hover:bg-[#F5F7F5] dark:hover:bg-[#121714] hover:text-[#111111] dark:hover:text-white"
      }`}
    >
      {/* Active accent bar on left */}
      {isActive && (
        <span className="absolute left-0 top-2 bottom-2 w-1 rounded-r-full bg-[#22C55E]" />
      )}
      <Icon
        className={`h-5 w-5 shrink-0 transition-colors ${
          isActive ? "text-[#22C55E]" : "text-[#6B7280] dark:text-[#9CA3AF] group-hover:text-[#111111] dark:group-hover:text-white"
        }`}
      />
      <span className="truncate">{item.label}</span>
    </Link>
  );
};

export default NavigationItem;
