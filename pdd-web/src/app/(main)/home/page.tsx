"use client";

import React, { useState, useEffect, useMemo, useContext } from "react";
import { AuthContext } from "@/context/AuthContext";
import { LAW_CATEGORIES } from "@/data/seed/categories";
import { SCENARIOS_METADATA } from "@/data/seed/scenarios";
import { progressService } from "@/services/progressService";
import { BookmarkService } from "@/lib/bookmarks/bookmarkService";
import { XpCalculator } from "@/lib/progress/xpCalculator";
import { AchievementEvaluator } from "@/lib/achievements/achievementEvaluator";
import { userRepository } from "@/lib/repositories/UserRepository";

import { WelcomeHeader } from "@/components/dashboard/WelcomeHeader";
import { ContinueLearningCard, getContinueLearningData } from "@/components/dashboard/ContinueLearningCard";
import { QuickStats } from "@/components/dashboard/QuickStats";
import { QuickActions } from "@/components/dashboard/QuickActions";
import { CategoryProgressCard } from "@/components/progress/CategoryProgressCard";

export default function HomePage() {
  const auth = useContext(AuthContext);
  const user = auth?.user;
  const userProfile = auth?.userProfile;
  const preferredLanguage = userProfile?.preferredLanguage || "en";
  const isTamil = preferredLanguage === "ta";
  const userId = user?.uid;

  const [completedIds, setCompletedIds] = useState<string[]>([]);
  const [savedSummariesCount, setSavedSummariesCount] = useState<number>(0);
  const [currentStreak, setCurrentStreak] = useState<number>(1);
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
    }

    // Sync from Firestore if authenticated
    if (userId) {
      progressService.syncFromFirestore(userId).then((ids) => {
        setCompletedIds((prev) => Array.from(new Set([...prev, ...ids])));
      });

      BookmarkService.syncFromFirestore(userId).then((summaries) => {
        setSavedSummariesCount((prev) => Math.max(prev, summaries.length));
      });

      userRepository
        .getUserProfile(userId)
        .then((profile) => {
          if (profile) {
            if (typeof profile.totalXP === "number") setFirestoreXp(profile.totalXP);
            if (typeof profile.currentStreak === "number") setCurrentStreak(profile.currentStreak);
          }
        })
        .catch((e) => console.error("Failed to read user stats via UserRepository", e));
    }
  }, [userId, userProfile]);

  // Memoized Total XP & Rank Calculation (reusing exact logic from Progress page)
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

  const continueData = useMemo(() => {
    return getContinueLearningData(completedIds);
  }, [completedIds]);

  const displayName = userProfile?.name || user?.displayName || "Learner";

  return (
    <div className="min-h-screen pb-16">
      <div className="max-w-6xl mx-auto px-4 sm:px-6 pt-4 space-y-8">
        {/* 1. Welcome Header Section with Dynamic Greeting & Level Progress */}
        <WelcomeHeader
          displayName={displayName}
          rank={rank}
          totalXp={totalXp}
          currentStreak={currentStreak}
          isTamil={isTamil}
          preferredLanguage={preferredLanguage}
        />

        {/* 2. Quick Actions 4-Button Row */}
        <QuickActions
          nextScenarioId={continueData.nextScenario?.id}
          isTamil={isTamil}
        />

        {/* 3. Quick Stats Grid Section */}
        <QuickStats
          completedScenariosCount={completedIds.length}
          totalXp={totalXp}
          unlockedBadgesCount={unlockedBadgesCount}
          currentStreak={currentStreak}
          isTamil={isTamil}
        />

        {/* 4. Continue Learning Card Section */}
        <ContinueLearningCard
          completedIds={completedIds}
          isTamil={isTamil}
          preferredLanguage={preferredLanguage}
        />

        {/* 5. Category Progress Section */}
        <div className="space-y-4">
          <div className="flex items-center justify-between">
            <h3 className="text-xs font-extrabold uppercase tracking-wider text-gray-400 px-1">
              {isTamil ? "சட்டத் தொகுதிகள் முன்னேற்றம்" : "Category Progress"}
            </h3>
            <span className="text-xs font-semibold text-gray-400">
              {isTamil ? "அனைத்து 4 சட்டத் தொகுதிகள்" : "All 4 Legal Modules"}
            </span>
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
      </div>
    </div>
  );
}
