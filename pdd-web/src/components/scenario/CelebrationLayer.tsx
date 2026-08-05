"use client";

import React, { useEffect } from "react";
import confetti from "canvas-confetti";

export interface CelebrationLayerProps {
  trigger?: boolean;
}

export const CelebrationLayer: React.FC<CelebrationLayerProps> = ({ trigger = true }) => {
  useEffect(() => {
    if (!trigger) return;

    // Check prefers-reduced-motion
    const prefersReducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    if (prefersReducedMotion) return;

    try {
      // Fire particle confetti explosion
      confetti({
        particleCount: 75,
        spread: 70,
        origin: { y: 0.6 },
        colors: ["#22C55E", "#16A34A", "#2ECC71", "#F39C12", "#3B82F6"],
        disableForReducedMotion: true,
      });

      // Second light burst at 250ms
      const timer = setTimeout(() => {
        confetti({
          particleCount: 35,
          angle: 60,
          spread: 55,
          origin: { x: 0 },
          colors: ["#22C55E", "#F39C12"],
        });
        confetti({
          particleCount: 35,
          angle: 120,
          spread: 55,
          origin: { x: 1 },
          colors: ["#22C55E", "#3B82F6"],
        });
      }, 250);

      return () => clearTimeout(timer);
    } catch (e) {
      console.error("Failed to execute celebration confetti layer", e);
    }
  }, [trigger]);

  return null;
};
