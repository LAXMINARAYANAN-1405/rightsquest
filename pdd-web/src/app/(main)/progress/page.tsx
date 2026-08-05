"use client";

import React, { useState, useEffect, useMemo, useContext } from "react";
import { AuthContext } from "@/context/AuthContext";
import { LAW_CATEGORIES } from "@/data/seed/categories";
import { SCENARIOS_METADATA } from "@/data/seed/scenarios";
import { progressService } from "@/services/progressService";
import { BookmarkService } from "@/lib/bookmarks/bookmarkService";
import { XpCalculator } from "@/lib/progress/xpCalculator";
import { AchievementEvaluator } from "@/lib/achievements/achievementEvaluator";
import { PageHeader } from "@/components/common/PageHeader";
import { ProfileSummaryCard } from "@/components/progress/ProfileSummaryCard";
import { LiteracyRankCard } from "@/components/progress/LiteracyRankCard";
import { CategoryProgressCard } from "@/components/progress/CategoryProgressCard";
import { StatisticsCards } from "@/components/progress/StatisticsCards";
import { WeeklyActivityChart } from "@/components/progress/WeeklyActivityChart";
import { AchievementsGrid } from "@/components/progress/AchievementsGrid";
import { ProgressEmptyState } from "@/components/progress/ProgressEmptyState";
import { userRepository } from "@/lib/repositories/UserRepository";

export default function ProgressPage() {
  const auth = useContext(AuthContext);
  const user = auth?.user;
  const userProfile = auth?.userProfile;
  const preferredLanguage = userProfile?.preferredLanguage || "en";
  const isTamil = preferredLanguage === "ta";
  const userId = user?.uid;

  const [completedIds, setCompletedIds] = useState<string[]>([]);
  const [savedSummariesCount, setSavedSummariesCount] = useState<number>(0);
  const [currentStreak, setCurrentStreak] = useState<number>(1);
  const [lastActiveDate, setLastActiveDate] = useState<number>(Date.now());
  const [firestoreXp, setFirestoreXp] = useState<number | null>(null);

  // Sync user stats on mount or user change
  useEffect(() => {
    // Local storage initial reads
    const initialCompleted = progressService.getCompletedScenarioIds();
    const initialSaved = BookmarkService.getSavedSummaries();
    setCompletedIds(initialCompleted);
    setSavedSummariesCount(initialSaved.length);

    const localProfile = userRepository.getProfileFromLocalCache() || userProfile;
    if (localProfile) {
      if (typeof localProfile.totalXP === "number") setFirestoreXp(localProfile.totalXP);
      if (typeof localProfile.currentStreak === "number") setCurrentStreak(localProfile.currentStreak);
      if (typeof localProfile.lastActiveDate === "number") setLastActiveDate(localProfile.lastActiveDate);
    }

    // Sync from Firestore if authenticated
    if (userId) {
      progressService.syncFromFirestore(userId).then((ids) => {
        setCompletedIds((prev) => Array.from(new Set([...prev, ...ids])));
      });

      BookmarkService.syncFromFirestore(userId).then((summaries) => {
        setSavedSummariesCount((prev) => Math.max(prev, summaries.length));
      });

      // Fetch user profile stats via UserRepository
      userRepository
        .getUserProfile(userId)
        .then((profile) => {
          if (profile) {
            if (typeof profile.totalXP === "number") setFirestoreXp(profile.totalXP);
            if (typeof profile.currentStreak === "number") setCurrentStreak(profile.currentStreak);
            if (typeof profile.lastActiveDate === "number") setLastActiveDate(profile.lastActiveDate);
          }
        })
        .catch((e) => console.error("Failed to read user stats via UserRepository", e));
    }
  }, [userId, userProfile]);

  // Memoized Total XP & Legal Rank Calculation
  const totalXp = useMemo(() => {
    const calculatedXp = XpCalculator.calculateTotalXp(completedIds.length, savedSummariesCount);
    if (typeof firestoreXp === "number" && firestoreXp > calculatedXp) {
      return firestoreXp;
    }
    return calculatedXp;
  }, [firestoreXp, completedIds.length, savedSummariesCount]);

  const rank = useMemo(() => {
    return XpCalculator.getRankForXp(totalXp);
  }, [totalXp]);

  // Memoized 11 Achievement Badges Evaluation
  const badges = useMemo(() => {
    return AchievementEvaluator.evaluateAchievements(
      completedIds,
      savedSummariesCount,
      currentStreak
    );
  }, [completedIds, savedSummariesCount, currentStreak]);

  const unlockedBadgesCount = useMemo(() => {
    return badges.filter((b) => b.isUnlocked).length;
  }, [badges]);

  return (
    <div className="min-h-screen pb-16">
      <div className="max-w-6xl mx-auto px-4 sm:px-6 pt-4 space-y-8">
        {/* Page Header */}
        <PageHeader
          title={isTamil ? "கற்றல் முன்னேற்றம் & சாதனைகள்" : "Learning Progress & Achievements"}
          description={
            isTamil
              ? "உங்கள் சட்ட விழிப்புணர்வு புள்ளிகள், நிலை, மற்றும் சாதனைகளைக் கண்காணிக்கவும்."
              : "Track your legal literacy score, rank tier, category completion, and unlocked badges."
          }
        />

        {/* 1. Profile Summary Card */}
        <ProfileSummaryCard
          displayName={userProfile?.name || user?.displayName || ""}
          email={userProfile?.email || user?.email || "learner@rightsquest.app"}
          rank={rank}
          totalXp={totalXp}
          currentStreak={currentStreak}
          isTamil={isTamil}
          preferredLanguage={preferredLanguage}
        />

        {/* 2. Key Statistics Grid */}
        <StatisticsCards
          completedScenariosCount={completedIds.length}
          savedSummariesCount={savedSummariesCount}
          totalXp={totalXp}
          unlockedBadgesCount={unlockedBadgesCount}
          currentStreak={currentStreak}
          isTamil={isTamil}
        />

        {/* Empty State Banner if no scenarios completed */}
        {completedIds.length === 0 && <ProgressEmptyState isTamil={isTamil} />}

        {/* 3. Responsive 2-Column Section: Legal Literacy Rank + Weekly Activity */}
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
          <div className="lg:col-span-6">
            <LiteracyRankCard
              rank={rank}
              totalXp={totalXp}
              isTamil={isTamil}
              preferredLanguage={preferredLanguage}
            />
          </div>
          <div className="lg:col-span-6">
            <WeeklyActivityChart
              currentStreak={currentStreak}
              lastActiveDate={lastActiveDate}
              isTamil={isTamil}
            />
          </div>
        </div>

        {/* 4. Category Progress Grid */}
        <div>
          <div className="mb-4">
            <h3 className="text-base sm:text-lg font-bold text-white">
              {isTamil ? "சட்டத் தொகுதிகள் முன்னேற்றம்" : "Law Categories Progress"}
            </h3>
            <p className="text-xs text-gray-400">
              {isTamil ? "அனைத்து 4 சட்டப் பிரிவுகளிலும் உங்கள் முன்னேற்றத்தைப் பார்க்கவும்." : "Completion breakdown across all 4 legal categories."}
            </p>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
            {LAW_CATEGORIES.map((category) => {
              const categoryScenarios = SCENARIOS_METADATA.filter(
                (s) => s.categoryId === category.id
              );
              const totalCount = categoryScenarios.length || 5;
              const completedCount = categoryScenarios.filter((s) =>
                completedIds.includes(s.id)
              ).length;
              const percentage = Math.round((completedCount / totalCount) * 100);

              return (
                <CategoryProgressCard
                  key={category.id}
                  category={category}
                  completedCount={completedCount}
                  totalCount={totalCount}
                  percentage={percentage}
                  isTamil={isTamil}
                  preferredLanguage={preferredLanguage}
                />
              );
            })}
          </div>
        </div>

        {/* 5. Achievement Grid Section */}
        <AchievementsGrid
          badges={badges}
          isTamil={isTamil}
          preferredLanguage={preferredLanguage}
        />
      </div>
    </div>
  );
}
