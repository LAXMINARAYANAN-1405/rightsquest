"use client";

import React, { useState, useEffect, useContext } from "react";
import Link from "next/link";
import { useParams, useRouter } from "next/navigation";
import { LAW_CATEGORIES } from "@/data/seed/categories";
import { SCENARIOS_METADATA } from "@/data/seed/scenarios";
import { LEGAL_FACTS } from "@/data/seed/legalFacts";
import { HeroBanner } from "@/components/learn/HeroBanner";
import { LegalProvisionsAccordion } from "@/components/learn/LegalProvisionsAccordion";
import { ScenarioList } from "@/components/learn/ScenarioList";
import { progressService } from "@/services/progressService";
import { AuthContext } from "@/context/AuthContext";

export default function ModuleDetailPage() {
  const params = useParams();
  const router = useRouter();
  const moduleId = (params?.moduleId as string) || "";

  const auth = useContext(AuthContext);
  const userProfile = auth?.userProfile;
  const preferredLanguage = userProfile?.preferredLanguage || "en";
  const isTamil = preferredLanguage === "ta";

  const [completedIds, setCompletedIds] = useState<string[]>([]);

  useEffect(() => {
    const localIds = progressService.getCompletedScenarioIds();
    setCompletedIds(localIds);
    if (auth?.user?.uid) {
      progressService.syncFromFirestore(auth.user.uid).then((syncedIds) => {
        setCompletedIds((prev) => Array.from(new Set([...prev, ...syncedIds])));
      });
    }
  }, [auth?.user?.uid]);

  // Lookup target category metadata
  const category = LAW_CATEGORIES.find((c) => c.id === moduleId);

  // If invalid module ID, render Error View
  if (!category) {
    return (
      <div className="min-h-screen flex items-center justify-center p-6 text-center">
        <div className="rounded-2xl border border-white/10 bg-[#121714] p-8 max-w-md w-full">
          <div className="text-4xl mb-3">⚠️</div>
          <h2 className="text-xl font-bold text-white mb-2">
            {isTamil ? "சட்டத் தொகுதி பெறப்படவில்லை" : "Module Not Found"}
          </h2>
          <p className="text-xs text-gray-400 mb-6">
            {isTamil
              ? `தேடப்பட்ட '${moduleId}' சட்டத் தொகுதி அமைப்பில் காணப்படவில்லை.`
              : `The requested law module '${moduleId}' could not be located.`}
          </p>
          <Link
            href="/learn"
            className="inline-flex items-center justify-center gap-2 rounded-xl bg-[#22C55E] px-5 py-2.5 text-xs font-bold text-black hover:bg-[#16A34A] transition-all"
          >
            <span>{isTamil ? "← கற்றல் பக்கத்திற்குத் திரும்ப" : "← Back to Modules"}</span>
          </Link>
        </div>
      </div>
    );
  }

  // Filter category scenarios & legal facts
  const categoryScenarios = SCENARIOS_METADATA.filter(
    (s) => s.categoryId === category.id
  );
  const categoryFacts = LEGAL_FACTS.filter((f) => f.categoryId === category.id);

  const totalCount = categoryScenarios.length || 5;
  const completedCount = categoryScenarios.filter((s) =>
    completedIds.includes(s.id)
  ).length;
  const percentage = Math.round((completedCount / totalCount) * 100);

  return (
    <div className="min-h-screen pb-16">
      <div className="max-w-6xl mx-auto px-4 sm:px-6 pt-4">
        {/* Top Back Navigation Bar */}
        <div className="mb-6 flex items-center justify-between">
          <Link
            href="/learn"
            className="inline-flex items-center gap-2 rounded-xl border border-white/10 bg-[#121714] px-4 py-2 text-xs sm:text-sm font-semibold text-gray-300 hover:border-[#22C55E]/50 hover:text-white transition-all"
          >
            <span>←</span>
            <span>{isTamil ? "தொகுதிகளுக்குத் திரும்ப" : "Back to Modules"}</span>
          </Link>

          <span className="text-xs text-gray-400 font-medium hidden sm:inline-block">
            RightsQuest Legal Modules
          </span>
        </div>

        {/* Hero Banner Component */}
        <div className="mb-8">
          <HeroBanner
            category={category}
            completedCount={completedCount}
            totalCount={totalCount}
            percentage={percentage}
            preferredLanguage={preferredLanguage}
          />
        </div>

        {/* Responsive Grid View: Desktop 2-Column Split View vs Mobile Single Column */}
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-8">
          {/* Key Legal Provisions Accordion Column */}
          <div className="lg:col-span-6">
            <LegalProvisionsAccordion
              facts={categoryFacts}
              preferredLanguage={preferredLanguage}
            />
          </div>

          {/* Scenarios List Column */}
          <div className="lg:col-span-6">
            <ScenarioList
              scenarios={categoryScenarios}
              completedScenarioIds={completedIds}
              preferredLanguage={preferredLanguage}
            />
          </div>
        </div>
      </div>
    </div>
  );
}
