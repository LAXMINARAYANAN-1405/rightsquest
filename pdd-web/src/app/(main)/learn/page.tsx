"use client";

import React, { useState, useEffect, useContext } from "react";
import { LAW_CATEGORIES } from "@/data/seed/categories";
import { SCENARIOS_METADATA } from "@/data/seed/scenarios";
import { LawCategoryCard } from "@/components/cards/LawCategoryCard";
import { progressService } from "@/services/progressService";
import { AuthContext } from "@/context/AuthContext";
import { PageHeader } from "@/components/common/PageHeader";

export default function LearnHomePage() {
  const auth = useContext(AuthContext);
  const userProfile = auth?.userProfile;
  const preferredLanguage = userProfile?.preferredLanguage || "en";
  const isTamil = preferredLanguage === "ta";

  const [searchQuery, setSearchQuery] = useState("");
  const [activeFilter, setActiveFilter] = useState("all");
  const [completedIds, setCompletedIds] = useState<string[]>([]);

  useEffect(() => {
    // Initial fetch from localStorage
    setCompletedIds(progressService.getCompletedScenarioIds());

    // Sync from Firestore if authenticated
    if (auth?.user?.uid) {
      progressService.syncFromFirestore(auth.user.uid).then((ids) => {
        setCompletedIds(ids);
      });
    }
  }, [auth?.user?.uid]);

  // Filter categories by difficulty or status
  const filterChips = [
    { id: "all", labelEn: "All Modules", labelTa: "அனைத்தும்" },
    { id: "Beginner", labelEn: "Beginner", labelTa: "தொடக்கநிலை" },
    { id: "Intermediate", labelEn: "Intermediate", labelTa: "இடைநிலை" },
    { id: "Advanced", labelEn: "Advanced", labelTa: "மேல்நிலை" },
    { id: "completed", labelEn: "Completed", labelTa: "முடிந்தவை" },
  ];

  const filteredCategories = LAW_CATEGORIES.filter((category) => {
    // 1. Search Query Filter
    const matchesSearch =
      category.titleEn.toLowerCase().includes(searchQuery.toLowerCase()) ||
      category.titleTa.toLowerCase().includes(searchQuery.toLowerCase()) ||
      category.descriptionEn.toLowerCase().includes(searchQuery.toLowerCase()) ||
      category.descriptionTa.toLowerCase().includes(searchQuery.toLowerCase());

    if (!matchesSearch) return false;

    // 2. Filter Chip Selection
    if (activeFilter === "all") return true;

    if (activeFilter === "completed") {
      const categoryScenarios = SCENARIOS_METADATA.filter(
        (s) => s.categoryId === category.id
      );
      const isAllDone =
        categoryScenarios.length > 0 &&
        categoryScenarios.every((s) => completedIds.includes(s.id));
      return isAllDone;
    }

    return category.level === activeFilter;
  });

  return (
    <div className="min-h-screen pb-12">
      <div className="max-w-6xl mx-auto px-4 sm:px-6">
        {/* Page Header */}
        <PageHeader
          title={isTamil ? "சட்ட கற்றல் தொகுதிகள்" : "Legal Learning Modules"}
          description={
            isTamil
              ? "அத்தியாவசிய சட்டப் பிரிவுகள் மற்றும் நடைமுறை உரிமைகளை ஆராயுங்கள்."
              : "Explore interactive law categories, key statutory provisions, and practical scenarios."
          }
        />

        {/* Search Bar & Filter Chips Toolbar */}
        <div className="mb-8 space-y-4">
          <div className="relative max-w-xl">
            <input
              type="text"
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              placeholder={
                isTamil
                  ? "சட்டங்கள் அல்லது தலைப்புகளைத் தேடுங்கள்..."
                  : "Search legal modules, acts, or keywords..."
              }
              className="w-full rounded-2xl border border-white/10 bg-[#121714] py-3.5 pl-11 pr-10 text-sm text-white placeholder-gray-400 focus:border-[#22C55E] focus:outline-none focus:ring-1 focus:ring-[#22C55E] transition-all"
            />
            <span className="absolute left-4 top-3.5 text-base text-gray-400">
              🔍
            </span>
            {searchQuery && (
              <button
                onClick={() => setSearchQuery("")}
                className="absolute right-3.5 top-3.5 text-xs text-gray-400 hover:text-white"
              >
                ✕
              </button>
            )}
          </div>

          {/* Filter Chips */}
          <div className="flex items-center gap-2 overflow-x-auto pb-2 scrollbar-none">
            {filterChips.map((chip) => {
              const isActive = activeFilter === chip.id;
              return (
                <button
                  key={chip.id}
                  onClick={() => setActiveFilter(chip.id)}
                  className={`shrink-0 rounded-xl border px-3.5 py-1.5 text-xs font-semibold transition-all duration-200 ${
                    isActive
                      ? "border-[#22C55E] bg-[#22C55E] text-black shadow-md shadow-[#22C55E]/20"
                      : "border-white/10 bg-[#121714] text-gray-300 hover:border-white/20 hover:text-white"
                  }`}
                >
                  {isTamil ? chip.labelTa : chip.labelEn}
                </button>
              );
            })}
          </div>
        </div>

        {/* Grid of Law Category Cards */}
        {filteredCategories.length > 0 ? (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            {filteredCategories.map((category) => {
              const categoryScenarios = SCENARIOS_METADATA.filter(
                (s) => s.categoryId === category.id
              );
              const totalCount = categoryScenarios.length || 5;
              const completedCount = categoryScenarios.filter((s) =>
                completedIds.includes(s.id)
              ).length;
              const percentage = Math.round((completedCount / totalCount) * 100);

              return (
                <LawCategoryCard
                  key={category.id}
                  category={category}
                  completedCount={completedCount}
                  totalCount={totalCount}
                  percentage={percentage}
                  preferredLanguage={preferredLanguage}
                />
              );
            })}
          </div>
        ) : (
          /* Empty State Placeholder */
          <div className="rounded-2xl border border-white/10 bg-[#121714] p-12 text-center my-8">
            <div className="text-4xl mb-3">🔍</div>
            <h3 className="text-lg font-bold text-white mb-1">
              {isTamil ? "முடிவுகள் ஏதும் கிடைக்கவில்லை" : "No Modules Found"}
            </h3>
            <p className="text-xs sm:text-sm text-gray-400 max-w-md mx-auto mb-4">
              {isTamil
                ? "உங்கள் தேடலுக்கு ஏற்ற சட்டத் தொகுதிகள் எதுவுமில்லை. வேறு சொற்களை முயற்சித்துப் பாருங்கள்."
                : "No legal modules match your search filter query. Try searching for different keywords."}
            </p>
            <button
              onClick={() => {
                setSearchQuery("");
                setActiveFilter("all");
              }}
              className="inline-flex items-center gap-2 rounded-xl bg-[#22C55E] px-4 py-2 text-xs font-bold text-black hover:bg-[#16A34A] transition-all"
            >
              <span>{isTamil ? "அனைத்து தொகுதிகளையும் பார்க்க" : "Clear Filters"}</span>
            </button>
          </div>
        )}
      </div>
    </div>
  );
}
