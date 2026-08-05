"use client";

import React from "react";
import Link from "next/link";

export interface ProgressEmptyStateProps {
  isTamil?: boolean;
}

export const ProgressEmptyState: React.FC<ProgressEmptyStateProps> = ({
  isTamil = false,
}) => {
  return (
    <div className="rounded-2xl border border-white/10 bg-[#121714] p-10 text-center my-6">
      <div className="text-4xl mb-3">🌱</div>
      <h3 className="text-lg font-bold text-white mb-1">
        {isTamil ? "கற்றலைத் தொடங்குங்கள்!" : "Start Your Legal Learning Journey!"}
      </h3>
      <p className="text-xs sm:text-sm text-gray-400 max-w-md mx-auto mb-5 leading-relaxed">
        {isTamil
          ? "நீங்கள் இன்னும் எந்த சட்டக் காட்சியையும் தொடங்கவில்லை. காட்சிகளை முடித்து உங்கள் விழிப்புணர்வு புள்ளிகளை உயர்த்துங்கள்!"
          : "You haven't completed any legal scenarios yet. Play interactive scenarios to earn XP, level up your rank, and unlock achievements!"}
      </p>

      <Link
        href="/learn"
        className="inline-flex items-center gap-2 rounded-xl bg-[#22C55E] px-5 py-2.5 text-xs font-bold text-black hover:bg-[#16A34A] transition-all"
      >
        <span>{isTamil ? "கற்றல் தொகுதிகளுக்குச் செல்ல →" : "Explore Law Modules →"}</span>
      </Link>
    </div>
  );
};
