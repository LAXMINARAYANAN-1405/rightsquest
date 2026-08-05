"use client";

import React, { useState, useContext } from "react";
import { useRouter } from "next/navigation";
import { useScenarioEngine } from "@/hooks/useScenarioEngine";
import { ScenarioHeader } from "./ScenarioHeader";
import { ScenarioStageRenderer } from "./ScenarioStageRenderer";
import { QuitScenarioDialog } from "./QuitScenarioDialog";
import { ScenarioErrorView } from "./ScenarioErrorView";
import { AuthContext } from "@/context/AuthContext";

export const ScenarioPlayerContainer: React.FC = () => {
  const router = useRouter();
  const auth = useContext(AuthContext);
  const userProfile = auth?.userProfile;
  const preferredLanguage = userProfile?.preferredLanguage || "en";
  const isTamil = preferredLanguage === "ta";

  const { scenario, state, currentStage, isLoading, error } = useScenarioEngine();
  const [showQuitModal, setShowQuitModal] = useState(false);

  if (isLoading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="flex flex-col items-center gap-3">
          <div className="h-8 w-8 animate-spin rounded-full border-2 border-[#22C55E] border-t-transparent" />
          <span className="text-xs font-semibold text-gray-400">
            {isTamil ? "காட்சி ஏற்றப்படுகிறது..." : "Loading Scenario Engine..."}
          </span>
        </div>
      </div>
    );
  }

  if (error || !scenario || !state || !currentStage) {
    return <ScenarioErrorView errorMessage={error || "Scenario error"} isTamil={isTamil} />;
  }

  const handleConfirmQuit = () => {
    setShowQuitModal(false);
    router.push(`/learn/${scenario.categoryId}`);
  };

  return (
    <div className="min-h-screen bg-[#0B0F0C] text-white flex flex-col justify-between">
      <div>
        {/* Header Bar */}
        <ScenarioHeader
          currentStageId={state.currentStageId}
          retryCount={state.retryCount}
          onQuit={() => setShowQuitModal(true)}
          isTamil={isTamil}
        />

        {/* Main Stage View Shell: Padded container with max width 800px */}
        <main className="max-w-4xl mx-auto px-4 py-6 sm:px-6">
          <ScenarioStageRenderer isTamil={isTamil} preferredLanguage={preferredLanguage} />
        </main>
      </div>

      {/* Quit Confirmation Dialog */}
      <QuitScenarioDialog
        isOpen={showQuitModal}
        onConfirmQuit={handleConfirmQuit}
        onCancel={() => setShowQuitModal(false)}
        isTamil={isTamil}
      />
    </div>
  );
};
