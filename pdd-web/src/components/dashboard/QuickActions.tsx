"use client";

import React from "react";
import Link from "next/link";

export interface QuickActionsProps {
  nextScenarioId?: string;
  isTamil?: boolean;
}

export const QuickActions: React.FC<QuickActionsProps> = ({
  nextScenarioId,
  isTamil = false,
}) => {
  const actions = [
    {
      icon: "▶️",
      titleEn: "Continue Learning",
      titleTa: "தொடர்ந்து கற்க",
      href: nextScenarioId ? `/scenario/${nextScenarioId}` : "/learn",
      color: "border-[#22C55E]/30 bg-[#22C55E]/10 text-[#22C55E]",
    },
    {
      icon: "📊",
      titleEn: "Progress",
      titleTa: "முன்னேற்றம்",
      href: "/progress",
      color: "border-blue-500/30 bg-blue-500/10 text-blue-400",
    },
    {
      icon: "📖",
      titleEn: "Library",
      titleTa: "நூலகம்",
      href: "/library",
      color: "border-purple-500/30 bg-purple-500/10 text-purple-400",
    },
    {
      icon: "⚙️",
      titleEn: "Settings",
      titleTa: "அமைப்புகள்",
      href: "/settings",
      color: "border-gray-500/30 bg-white/5 text-gray-300",
    },
  ];

  return (
    <div className="space-y-3">
      <h3 className="text-xs font-extrabold uppercase tracking-wider text-gray-400 px-1">
        {isTamil ? "விரைவுச் செயல்பாடுகள்" : "Quick Actions"}
      </h3>

      <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
        {actions.map((action, idx) => (
          <Link
            key={idx}
            href={action.href}
            className={`flex items-center gap-3 rounded-2xl border ${action.color} p-4 shadow-md transition-all hover:scale-[1.02] hover:shadow-lg`}
          >
            <span className="text-xl">{action.icon}</span>
            <span className="text-xs font-bold text-white leading-tight">
              {isTamil ? action.titleTa : action.titleEn}
            </span>
          </Link>
        ))}
      </div>
    </div>
  );
};
