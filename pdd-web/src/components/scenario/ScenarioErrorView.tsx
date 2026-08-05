"use client";

import React from "react";
import Link from "next/link";

export interface ScenarioErrorViewProps {
  errorMessage: string;
  isTamil?: boolean;
}

export const ScenarioErrorView: React.FC<ScenarioErrorViewProps> = ({
  errorMessage,
  isTamil = false,
}) => {
  return (
    <div className="min-h-screen flex items-center justify-center p-6 text-center">
      <div className="rounded-2xl border border-white/10 bg-[#121714] p-8 max-w-md w-full shadow-2xl">
        <div className="mx-auto mb-3 flex h-16 w-16 items-center justify-center rounded-2xl bg-red-500/15 text-3xl text-red-400 border border-red-500/30">
          🚫
        </div>

        <h2 className="text-xl font-bold text-white mb-2">
          {isTamil ? "சட்டக் காட்சி கிடைக்கவில்லை" : "Scenario Unavailable"}
        </h2>

        <p className="text-xs text-gray-300 mb-6 leading-relaxed">
          {errorMessage || (isTamil ? "கேட்கப்பட்ட காட்சி அமைப்பில் காணப்படவில்லை." : "The requested scenario could not be loaded.")}
        </p>

        <Link
          href="/learn"
          className="inline-flex items-center justify-center gap-2 rounded-xl bg-[#22C55E] px-5 py-2.5 text-xs font-bold text-black hover:bg-[#16A34A] transition-all"
        >
          <span>←</span>
          <span>{isTamil ? "சட்டத் தொகுதிகளுக்குத் திரும்ப" : "Return to Law Modules"}</span>
        </Link>
      </div>
    </div>
  );
};
