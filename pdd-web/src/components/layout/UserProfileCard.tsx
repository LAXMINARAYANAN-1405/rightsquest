"use client";

import React from "react";
import { useAuth } from "@/hooks/useAuth";
import { LogOut, User as UserIcon } from "lucide-react";

interface UserProfileCardProps {
  showLogout?: boolean;
  className?: string;
}

export const UserProfileCard: React.FC<UserProfileCardProps> = ({
  showLogout = true,
  className = "",
}) => {
  const { user, userProfile, logout } = useAuth();

  const displayName = userProfile?.name || user?.displayName || "RightsQuest User";
  const email = userProfile?.email || user?.email || "";

  // Get initials for avatar badge
  const initials = displayName
    .split(" ")
    .map((word) => word[0])
    .join("")
    .toUpperCase()
    .slice(0, 2) || "RQ";

  return (
    <div
      className={`flex items-center justify-between gap-3 rounded-2xl border border-[#E0E0E0] dark:border-[#222824] bg-[#F5F7F5] dark:bg-[#121714] p-3 ${className}`}
    >
      <div className="flex items-center gap-3 min-w-0">
        {/* Avatar Circle */}
        <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-[#22C55E]/15 border border-[#22C55E]/30 text-sm font-bold text-[#22C55E]">
          {initials}
        </div>

        {/* User Info */}
        <div className="flex flex-col min-w-0">
          <span className="truncate text-sm font-semibold text-[#111111] dark:text-white">
            {displayName}
          </span>
          {email && (
            <span className="truncate text-xs text-[#6B7280] dark:text-[#9CA3AF]">
              {email}
            </span>
          )}
        </div>
      </div>

      {/* Logout Action */}
      {showLogout && (
        <button
          onClick={() => logout()}
          title="Log out"
          className="flex h-9 w-9 shrink-0 items-center justify-center rounded-xl text-[#6B7280] dark:text-[#9CA3AF] hover:bg-[#E74C3C]/10 hover:text-[#E74C3C] transition-colors"
        >
          <LogOut className="h-4 w-4" />
        </button>
      )}
    </div>
  );
};

export default UserProfileCard;
