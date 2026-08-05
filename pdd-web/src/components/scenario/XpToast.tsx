"use client";

import React from "react";
import { motion, AnimatePresence, useReducedMotion } from "framer-motion";

export interface XpToastProps {
  isVisible: boolean;
  message?: string;
  isTamil?: boolean;
}

export const XpToast: React.FC<XpToastProps> = ({
  isVisible,
  message,
  isTamil = false,
}) => {
  const shouldReduceMotion = useReducedMotion();

  const text =
    message ||
    (isTamil ? "+20 XP சட்ட நூலகத்தில் சேமிக்கப்பட்டது! 📚" : "+20 XP Saved to Library! 📚");

  return (
    <AnimatePresence>
      {isVisible && (
        <motion.div
          initial={shouldReduceMotion ? { opacity: 0 } : { y: 30, opacity: 0, scale: 0.9 }}
          animate={shouldReduceMotion ? { opacity: 1 } : { y: 0, opacity: 1, scale: 1 }}
          exit={shouldReduceMotion ? { opacity: 0 } : { y: -15, opacity: 0, scale: 0.95 }}
          transition={{ duration: 0.3, ease: "easeOut" }}
          className="fixed bottom-6 right-6 z-50 flex items-center gap-2.5 rounded-2xl border border-[#22C55E]/40 bg-[#121714] px-4 py-3 text-xs sm:text-sm font-bold text-white shadow-2xl shadow-[#22C55E]/20"
        >
          <span className="flex h-7 w-7 items-center justify-center rounded-xl bg-[#22C55E]/20 text-[#22C55E] text-base">
            ⚡
          </span>
          <span>{text}</span>
        </motion.div>
      )}
    </AnimatePresence>
  );
};
