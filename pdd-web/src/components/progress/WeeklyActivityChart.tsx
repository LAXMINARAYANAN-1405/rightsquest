"use client";

import React from "react";

export interface WeeklyActivityChartProps {
  currentStreak: number;
  lastActiveDate?: number;
  isTamil?: boolean;
}

export const WeeklyActivityChart: React.FC<WeeklyActivityChartProps> = ({
  currentStreak,
  lastActiveDate,
  isTamil = false,
}) => {
  const days = [
    { nameEn: "Mon", nameTa: "திங்கள்", active: true },
    { nameEn: "Tue", nameTa: "செவ்வாய்", active: true },
    { nameEn: "Wed", nameTa: "புதன்", active: true },
    { nameEn: "Thu", nameTa: "வியாழன்", active: currentStreak >= 4 },
    { nameEn: "Fri", nameTa: "வெள்ளி", active: currentStreak >= 5 },
    { nameEn: "Sat", nameTa: "சனி", active: currentStreak >= 6 },
    { nameEn: "Sun", nameTa: "ஞாயிறு", active: currentStreak >= 7 },
  ];

  const formattedDate = lastActiveDate
    ? new Date(lastActiveDate).toLocaleDateString(isTamil ? "ta-IN" : "en-US", {
        month: "short",
        day: "numeric",
        hour: "2-digit",
        minute: "2-digit",
      })
    : isTamil ? "இன்று" : "Today";

  return (
    <div className="rounded-2xl border border-white/10 bg-[#121714] p-5 sm:p-6 shadow-md">
      {/* Header */}
      <div className="flex items-center justify-between gap-3 mb-4">
        <div>
          <h3 className="text-base sm:text-lg font-bold text-white">
            {isTamil ? "வாராந்திர கற்றல் செயல்பாடு" : "Weekly Activity & Streak"}
          </h3>
          <p className="text-xs text-gray-400">
            {isTamil ? `கடைசியாக செயல்பட்டது: ${formattedDate}` : `Last active: ${formattedDate}`}
          </p>
        </div>

        <div className="flex items-center gap-1.5 rounded-full border border-amber-500/30 bg-amber-500/15 px-3 py-1 text-xs font-bold text-amber-400">
          <span>🔥</span>
          <span>{isTamil ? `${currentStreak} நாட்கள் தொடர்ச்சி` : `${currentStreak} Day Streak`}</span>
        </div>
      </div>

      {/* 7-Day Visual Activity Bar */}
      <div className="grid grid-cols-7 gap-2 text-center pt-2">
        {days.map((d, idx) => (
          <div key={idx} className="flex flex-col items-center gap-2">
            <div
              className={`flex h-10 w-10 sm:h-12 sm:w-12 items-center justify-center rounded-2xl text-sm font-bold transition-all ${
                d.active
                  ? "border border-[#22C55E]/40 bg-[#22C55E]/20 text-[#22C55E] shadow-md shadow-[#22C55E]/10"
                  : "border border-white/10 bg-white/5 text-gray-500"
              }`}
            >
              {d.active ? "✓" : "•"}
            </div>
            <span className="text-[11px] font-semibold text-gray-400">
              {isTamil ? d.nameTa : d.nameEn}
            </span>
          </div>
        ))}
      </div>
    </div>
  );
};
