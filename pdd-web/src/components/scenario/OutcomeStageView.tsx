"use client";

import React from "react";
import { ScenarioStage } from "@/lib/scenario/types";
import { OutcomeBanner } from "./OutcomeBanner";
import { getLocalizedText } from "@/utils/language";

export interface OutcomeStageViewProps {
  stage: ScenarioStage;
  onContinue: () => void;
  onRetry: () => void;
  isTamil?: boolean;
  preferredLanguage?: string;
}

export const OutcomeStageView: React.FC<OutcomeStageViewProps> = ({
  stage,
  onContinue,
  onRetry,
  isTamil = false,
  preferredLanguage = isTamil ? "ta" : "en",
}) => {
  const outcomeType = stage.outcomeType || "LOSS";
  const isSuccess = outcomeType === "SUCCESS";

  const titleContent = getLocalizedText(stage.titleEn, stage.titleTa, preferredLanguage);
  const textContent = getLocalizedText(stage.textEn, stage.textTa, preferredLanguage);

  const bannerTitle = titleContent.secondary
    ? `${titleContent.primary} / ${titleContent.secondary}`
    : titleContent.primary;

  return (
    <div className="space-y-6">
      {/* Outcome Banner */}
      <OutcomeBanner
        outcomeType={outcomeType}
        title={bannerTitle}
      />

      {/* Outcome Explanation Card */}
      <div className="rounded-2xl border border-white/10 bg-[#121714] p-5 sm:p-6 shadow-lg space-y-3">
        <p className="text-sm sm:text-base text-gray-200 leading-relaxed">
          {textContent.primary}
        </p>
        {textContent.secondary && (
          <p className="text-sm text-gray-400 font-normal">
            {textContent.secondary}
          </p>
        )}

        {/* Statutory Learning Note Box */}
        <div className="rounded-xl border border-blue-500/30 bg-blue-500/10 p-4 text-xs text-blue-300">
          <span className="font-bold block mb-1">
            💡 {preferredLanguage === "ta" ? "சட்டக் கற்றல் குறிப்பு:" : "Statutory Learning Note:"}
          </span>
          <span>
            {isSuccess
              ? preferredLanguage === "ta"
                ? "சட்டப்பூர்வ உரிமைகளை சுட்டிக்காட்டி எழுத்துப்பூர்வ ஆவணங்களை கோருவது நியாயமற்ற இழப்புகளைத் தவிர்க்கிறது."
                : "Demanding written receipts and citing relevant statutory provisions protects your rights."
              : preferredLanguage === "ta"
                ? "சட்டப்பூர்வ உரிமைகளை சரிபார்க்காமல் அமைதியாக ஏற்றால் நிதி அல்லது சட்ட இழப்பு ஏற்படக்கூடும்."
                : "Surrendering positions or acting aggressively without checking statutory provisions causes legal loss."}
          </span>
        </div>
      </div>

      {/* Transition Action Button */}
      <div>
        {isSuccess ? (
          <button
            onClick={onContinue}
            className="w-full rounded-xl bg-[#22C55E] py-3.5 px-6 text-sm font-bold text-black shadow-lg shadow-[#22C55E]/20 hover:bg-[#16A34A] transition-all"
          >
            {preferredLanguage === "ta" ? "சுருக்கத்திற்குச் செல்ல →" : "Continue to Summary →"}
          </button>
        ) : (
          <div className="flex flex-col sm:flex-row gap-3">
            <button
              onClick={onRetry}
              className="flex-1 rounded-xl bg-amber-500 py-3.5 px-6 text-sm font-bold text-black shadow-lg shadow-amber-500/20 hover:bg-amber-600 transition-all"
            >
              🔄 {preferredLanguage === "ta" ? "மீண்டும் முயற்சி செய்" : "Retry Scenario"}
            </button>
            <button
              onClick={onContinue}
              className="rounded-xl border border-white/20 bg-white/5 py-3.5 px-6 text-sm font-semibold text-white hover:bg-white/10 transition-all"
            >
              {preferredLanguage === "ta" ? "சுருக்கத்தைப் பார்க்க" : "View Summary"}
            </button>
          </div>
        )}
      </div>
    </div>
  );
};
