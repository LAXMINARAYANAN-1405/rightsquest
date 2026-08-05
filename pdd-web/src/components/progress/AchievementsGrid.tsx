"use client";

import React, { useState } from "react";
import { AchievementBadge } from "@/lib/achievements/achievementEvaluator";
import { AchievementCard } from "./AchievementCard";
import { AchievementDetailModal } from "./AchievementDetailModal";

export interface AchievementsGridProps {
  badges: AchievementBadge[];
  isTamil?: boolean;
  preferredLanguage?: string;
}

export const AchievementsGrid: React.FC<AchievementsGridProps> = ({
  badges,
  isTamil = false,
  preferredLanguage = isTamil ? "ta" : "en",
}) => {
  const [selectedBadge, setSelectedBadge] = useState<AchievementBadge | null>(null);

  const unlockedCount = badges.filter((b) => b.isUnlocked).length;

  return (
    <div className="space-y-4">
      {/* Header with Counter */}
      <div className="flex items-center justify-between">
        <div>
          <h3 className="text-base sm:text-lg font-bold text-white">
            {preferredLanguage === "ta" ? "சாதனைகள் & பதக்கங்கள்" : "Achievements & Badges"}
          </h3>
          <p className="text-xs text-gray-400">
            {preferredLanguage === "ta" ? "சட்ட விழிப்புணர்வு மைல்கற்களை அடைந்து பதக்கங்களை வெல்லுங்கள்." : "Earn badges by completing scenarios, retries, and daily streaks."}
          </p>
        </div>

        <span className="rounded-full bg-[#22C55E]/15 border border-[#22C55E]/30 px-3 py-1 text-xs font-bold text-[#22C55E]">
          {unlockedCount} / {badges.length} {preferredLanguage === "ta" ? "பெறப்பட்டது" : "Unlocked"}
        </span>
      </div>

      {/* Grid of 11 Badges */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
        {badges.map((badge) => (
          <AchievementCard
            key={badge.id}
            badge={badge}
            onClick={setSelectedBadge}
            isTamil={isTamil}
            preferredLanguage={preferredLanguage}
          />
        ))}
      </div>

      {/* Achievement Detail Modal */}
      <AchievementDetailModal
        isOpen={!!selectedBadge}
        badge={selectedBadge}
        onClose={() => setSelectedBadge(null)}
        isTamil={isTamil}
        preferredLanguage={preferredLanguage}
      />
    </div>
  );
};
