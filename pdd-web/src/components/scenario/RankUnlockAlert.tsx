"use client";

import React from "react";
import { motion, useReducedMotion } from "framer-motion";
import { LegalRank } from "@/lib/progress/xpCalculator";

export interface RankUnlockAlertProps {
  rank: LegalRank;
  isTamil?: boolean;
}

export const RankUnlockAlert: React.FC<RankUnlockAlertProps> = ({
  rank,
  isTamil = false,
}) => {
  const shouldReduceMotion = useReducedMotion();

  return (
    <motion.div
      initial={shouldReduceMotion ? { opacity: 0 } : { y: -20, opacity: 0, scale: 0.95 }}
      animate={shouldReduceMotion ? { opacity: 1 } : { y: 0, opacity: 1, scale: 1 }}
      transition={{ duration: 0.4, ease: "easeOut" }}
      className="mx-auto max-w-md rounded-2xl border border-[#22C55E]/40 bg-[#16241B] p-5 shadow-xl shadow-[#22C55E]/10"
    >
      <div className="flex items-center gap-4">
        {/* 360-degree Y-axis flip badge icon */}
        <motion.div
          initial={{ rotateY: 0 }}
          animate={{ rotateY: shouldReduceMotion ? 0 : 360 }}
          transition={{ duration: 0.8, ease: "easeInOut", delay: 0.2 }}
          className="flex h-14 w-14 shrink-0 items-center justify-center rounded-2xl bg-[#22C55E]/20 text-2xl text-[#22C55E] border border-[#22C55E]/40"
        >
          🏆
        </motion.div>

        <div className="text-left flex-1">
          <span className="text-[10px] font-bold text-[#22C55E] uppercase tracking-wider block mb-0.5">
            {isTamil ? `நிலை ${rank.level} அடைந்தது!` : `Level ${rank.level} Unlocked!`}
          </span>

          <h4 className="text-base font-extrabold text-white leading-tight">
            {isTamil ? rank.titleTa : rank.titleEn}
          </h4>

          <p className="text-xs text-gray-300 mt-1">
            {isTamil ? rank.labelTa : rank.labelEn}
          </p>

          {/* Animated Progress Bar */}
          <div className="mt-2.5">
            <div className="flex justify-between text-[10px] text-gray-400 font-semibold mb-1">
              <span>{isTamil ? "அடுத்த நிலைக்கு முன்னேற்றம்" : "Progress to Next Level"}</span>
              <span className="text-[#22C55E]">{rank.percentage}%</span>
            </div>
            <div className="h-2 w-full rounded-full bg-white/10 overflow-hidden">
              <motion.div
                initial={{ width: 0 }}
                animate={{ width: `${rank.percentage}%` }}
                transition={{ duration: 0.8, ease: "easeOut", delay: 0.4 }}
                className="h-full rounded-full bg-gradient-to-r from-[#22C55E] to-[#16A34A]"
              />
            </div>
          </div>
        </div>
      </div>
    </motion.div>
  );
};
