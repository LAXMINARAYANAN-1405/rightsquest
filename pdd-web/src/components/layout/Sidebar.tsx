"use client";

import React from "react";
import Link from "next/link";
import { usePathname } from "next/navigation";
import { Shield } from "lucide-react";
import { NAVIGATION_ITEMS } from "@/data/navigation";
import NavigationItem from "./NavigationItem";
import UserProfileCard from "./UserProfileCard";

export const Sidebar: React.FC = () => {
  const pathname = usePathname();

  return (
    <aside className="hidden md:flex w-64 flex-col shrink-0 border-r border-[#E0E0E0] dark:border-[#222824] bg-[#FFFFFF] dark:bg-[#0B0F0C] min-h-screen p-4 justify-between select-none">
      {/* Top Header & Brand Logo */}
      <div className="flex flex-col gap-6">
        <Link
          href="/home"
          className="flex items-center gap-3 px-2 py-1 transition-opacity hover:opacity-90"
        >
          <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-[#22C55E] text-white shadow-md shadow-[#22C55E]/20">
            <Shield className="h-6 w-6" />
          </div>
          <div className="flex flex-col">
            <span className="text-lg font-bold tracking-tight text-[#111111] dark:text-white">
              RightsQuest
            </span>
            <span className="text-[10px] font-medium text-[#6B7280] dark:text-[#9CA3AF] tracking-wider uppercase">
              Know Your Rights
            </span>
          </div>
        </Link>

        {/* Shared Navigation Configuration Consumer */}
        <nav className="flex flex-col gap-1">
          {NAVIGATION_ITEMS.map((item) => {
            const isActive =
              pathname === item.href ||
              (item.href !== "/home" && pathname.startsWith(item.href));

            return (
              <NavigationItem
                key={item.id}
                item={item}
                isActive={isActive}
                variant="sidebar"
              />
            );
          })}
        </nav>
      </div>

      {/* Bottom User Profile & Logout Card */}
      <div className="pt-4 border-t border-[#E0E0E0] dark:border-[#222824]">
        <UserProfileCard showLogout={true} />
      </div>
    </aside>
  );
};

export default Sidebar;
