"use client";

import React from "react";

export interface QuitScenarioDialogProps {
  isOpen: boolean;
  onConfirmQuit: () => void;
  onCancel: () => void;
  isTamil?: boolean;
}

export const QuitScenarioDialog: React.FC<QuitScenarioDialogProps> = ({
  isOpen,
  onConfirmQuit,
  onCancel,
  isTamil = false,
}) => {
  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/70 backdrop-blur-sm p-4">
      <div className="w-full max-w-sm rounded-2xl border border-white/10 bg-[#121714] p-6 text-center shadow-2xl">
        <div className="mx-auto mb-3 flex h-14 w-14 items-center justify-center rounded-2xl bg-amber-500/15 text-2xl text-amber-400 border border-amber-500/30">
          ⚠️
        </div>

        <h3 className="text-lg font-bold text-white mb-2">
          {isTamil ? "காட்சியிலிருந்து வெளியேறவா?" : "Quit Scenario?"}
        </h3>

        <p className="text-xs text-gray-300 mb-6 leading-relaxed">
          {isTamil
            ? "வெளியேறினால் இந்த அமர்வில் நீங்கள் தேர்வு செய்த விடைகள் சேமிக்கப்படாது."
            : "If you exit now, your current session progress will be lost."}
        </p>

        <div className="flex gap-3">
          <button
            onClick={onCancel}
            className="flex-1 rounded-xl border border-white/20 bg-white/5 py-2.5 text-xs font-semibold text-white hover:bg-white/10"
          >
            {isTamil ? "தொடர்ந்து விளையாடு" : "Keep Playing"}
          </button>
          <button
            onClick={onConfirmQuit}
            className="flex-1 rounded-xl bg-red-500/80 py-2.5 text-xs font-bold text-white hover:bg-red-600"
          >
            {isTamil ? "வெளியேறு" : "Yes, Exit"}
          </button>
        </div>
      </div>
    </div>
  );
};
