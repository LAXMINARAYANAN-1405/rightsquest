"use client";

import React, { useState, useEffect } from "react";

export interface XpCountUpProps {
  targetXp: number;
  durationMs?: number;
  delayMs?: number;
  onComplete?: () => void;
}

export const XpCountUp: React.FC<XpCountUpProps> = ({
  targetXp,
  durationMs = 1200,
  delayMs = 300,
  onComplete,
}) => {
  const [currentXp, setCurrentXp] = useState(0);

  useEffect(() => {
    // Check prefers-reduced-motion
    const prefersReducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    if (prefersReducedMotion) {
      setCurrentXp(targetXp);
      onComplete?.();
      return;
    }

    let animationFrameId: number;
    let startTime: number | null = null;

    const startTimer = setTimeout(() => {
      const step = (timestamp: number) => {
        if (!startTime) startTime = timestamp;
        const progress = Math.min((timestamp - startTime) / durationMs, 1);
        // easeOutCubic
        const easeProgress = 1 - Math.pow(1 - progress, 3);
        const value = Math.round(easeProgress * targetXp);

        setCurrentXp(value);

        if (progress < 1) {
          animationFrameId = requestAnimationFrame(step);
        } else {
          setCurrentXp(targetXp);
          onComplete?.();
        }
      };

      animationFrameId = requestAnimationFrame(step);
    }, delayMs);

    return () => {
      clearTimeout(startTimer);
      if (animationFrameId) cancelAnimationFrame(animationFrameId);
    };
  }, [targetXp, durationMs, delayMs, onComplete]);

  return <span className="font-extrabold text-[#22C55E]">⚡ +{currentXp} XP</span>;
};
