"use client";

import React, { useState } from "react";
import Link from "next/link";
import { motion, useReducedMotion } from "framer-motion";
import { Scenario } from "@/lib/scenario/types";
import { XpCalculator } from "@/lib/progress/xpCalculator";
import { SCENARIOS_METADATA } from "@/data/seed/scenarios";
import { CelebrationLayer } from "./CelebrationLayer";
import { XpCountUp } from "./XpCountUp";
import { RankUnlockAlert } from "./RankUnlockAlert";

export interface CompletedStageViewProps {
  scenario: Scenario;
  totalEarnedXp: number;
  onReturnToCategory: () => void;
  isTamil?: boolean;
}

export const CompletedStageView: React.FC<CompletedStageViewProps> = ({
  scenario,
  totalEarnedXp,
  onReturnToCategory,
  isTamil = false,
}) => {
  const shouldReduceMotion = useReducedMotion();
  const [showRankAlert, setShowRankAlert] = useState(false);
  const rank = XpCalculator.getRankForXp(totalEarnedXp);

  // Compute next sequential scenario within the same category
  const categoryScenarios = SCENARIOS_METADATA.filter(
    (s) => s.categoryId === scenario.categoryId
  ).sort((a, b) => a.orderIndex - b.orderIndex);

  const currentIndex = categoryScenarios.findIndex((s) => s.id === scenario.id);
  const nextScenario =
    currentIndex >= 0 && currentIndex < categoryScenarios.length - 1
      ? categoryScenarios[currentIndex + 1]
      : null;

  return (
    <div className="relative overflow-hidden rounded-2xl border border-[#22C55E]/30 bg-[#121714] p-6 sm:p-8 text-center shadow-2xl">
      {/* Particle Confetti Celebration Layer */}
      <CelebrationLayer trigger={true} />

      {/* Trophy Icon Spring Bounce */}
      <motion.div
        initial={shouldReduceMotion ? { opacity: 0 } : { scale: 0.5, opacity: 0, rotate: -10 }}
        animate={shouldReduceMotion ? { opacity: 1 } : { scale: 1, opacity: 1, rotate: 0 }}
        transition={{ type: "spring", stiffness: 300, damping: 15 }}
        className="mx-auto mb-4 flex h-20 w-20 items-center justify-center rounded-3xl bg-[#22C55E]/20 text-4xl border border-[#22C55E]/30 shadow-inner"
      >
        🏆
      </motion.div>

      <motion.h2
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.4, delay: 0.1 }}
        className="text-2xl sm:text-3xl font-extrabold text-white mb-2"
      >
        {isTamil ? "காட்சி வெற்றி பெறப்பட்டது!" : "Scenario Completed!"}
      </motion.h2>

      <motion.p
        initial={{ opacity: 0 }}
        animate={{ opacity: 1 }}
        transition={{ duration: 0.4, delay: 0.2 }}
        className="text-xs sm:text-sm text-gray-300 max-w-md mx-auto mb-6"
      >
        {isTamil
          ? `நீங்கள் '${scenario.titleTa}' காட்சியை வெற்றிகரமாக முடித்து சட்ட விழிப்புணர்வைப் பெற்றுள்ளீர்கள்.`
          : `You successfully mastered '${scenario.titleEn}' and protected statutory rights.`}
      </motion.p>

      {/* Earned XP Count-Up Animation Box */}
      <motion.div
        initial={{ scale: 0.9, opacity: 0 }}
        animate={{ scale: 1, opacity: 1 }}
        transition={{ duration: 0.4, delay: 0.25 }}
        className="mx-auto max-w-xs rounded-xl border border-white/10 bg-black/40 p-4 mb-6 shadow-inner"
      >
        <span className="text-xs font-semibold uppercase tracking-wider text-gray-400 block mb-1">
          {isTamil ? "பெறப்பட்ட அனுபவ புள்ளிகள்" : "Earned Experience Points"}
        </span>
        <div className="text-3xl font-extrabold">
          <XpCountUp
            targetXp={100}
            durationMs={1200}
            delayMs={300}
            onComplete={() => setShowRankAlert(true)}
          />
        </div>
      </motion.div>

      {/* Rank Level Alert Card */}
      <div className="mb-8">
        <RankUnlockAlert rank={rank} isTamil={isTamil} />
      </div>

      {/* Action Buttons */}
      <motion.div
        initial={{ opacity: 0, y: 15 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.4, delay: 0.4 }}
        className="flex flex-col sm:flex-row gap-3 justify-center max-w-md mx-auto"
      >
        <button
          onClick={onReturnToCategory}
          className="flex-1 rounded-xl border border-white/20 bg-white/5 py-3.5 px-5 text-xs sm:text-sm font-semibold text-white hover:bg-white/10 transition-all"
        >
          {isTamil ? "← சட்டத் தொகுதிக்குத் திரும்ப" : "← Return to Law Overview"}
        </button>

        {nextScenario ? (
          <Link
            href={`/scenario/${nextScenario.id}`}
            className="flex-1 rounded-xl bg-[#22C55E] py-3.5 px-5 text-xs sm:text-sm font-bold text-black shadow-lg shadow-[#22C55E]/20 hover:bg-[#16A34A] transition-all inline-flex items-center justify-center gap-1"
          >
            <span>{isTamil ? "அடுத்த காட்சிக்கு" : "Next Scenario"}</span>
            <span>→</span>
          </Link>
        ) : (
          <Link
            href={`/learn/${scenario.categoryId}`}
            className="flex-1 rounded-xl bg-[#22C55E] py-3.5 px-5 text-xs sm:text-sm font-bold text-black shadow-lg shadow-[#22C55E]/20 hover:bg-[#16A34A] transition-all inline-flex items-center justify-center gap-1"
          >
            <span>{isTamil ? "தொகுதி நிறைவடைந்தது" : "Module Complete"}</span>
            <span>→</span>
          </Link>
        )}
      </motion.div>
    </div>
  );
};
