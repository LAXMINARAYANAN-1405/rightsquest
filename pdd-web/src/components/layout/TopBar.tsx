"use client";

import React from "react";
import Link from "next/link";
import { usePathname } from "next/navigation";
import { Shield } from "lucide-react";
import { useAuth } from "@/hooks/useAuth";
import { getActiveNavigationItem } from "@/data/navigation";

export const TopBar: React.FC = () => {
  const pathname = usePathname();
  const { user, userProfile } = useAuth();
  const activeItem = getActiveNavigationItem(pathname);

  const displayName = userProfile?.name || user?.displayName || "RightsQuest User";
  const initials = displayName
    .split(" ")
    .map((w) => w[0])
    .join("")
    .toUpperCase()
    .slice(0, 2) || "RQ";

  return (
    <header className="sticky top-0 z-30 flex h-14 w-full items-center justify-between border-b border-[#E0E0E0] dark:border-[#222824] bg-white dark:bg-[#0B0F0C] px-4 md:hidden select-none">
      {/* App Branding */}
      <Link href="/home" className="flex items-center gap-2">
        <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-[#22C55E] text-white">
          <Shield className="h-4 w-4" />
        </div>
        <span className="text-base font-bold text-[#111111] dark:text-white">
          RightsQuest
        </span>
      </Link>

      {/* Current Page Title Badge */}
      <div className="flex items-center">
        <span className="text-xs font-semibold text-[#22C55E] bg-[#22C55E]/10 px-2.5 py-1 rounded-full border border-[#22C55E]/20">
          {activeItem.label}
        </span>
      </div>

      {/* User Avatar Only */}
      <Link href="/settings" title="View Profile & Settings">
        <div className="flex h-8 w-8 items-center justify-center rounded-full bg-[#22C55E]/15 border border-[#22C55E]/30 text-xs font-bold text-[#22C55E]">
          {initials}
        </div>
      </Link>
    </header>
  );
};

export default TopBar;
