"use client";

import React from "react";
import { motion, AnimatePresence, useReducedMotion } from "framer-motion";
import { useScenarioEngine } from "@/hooks/useScenarioEngine";
import { ContextStageView } from "./ContextStageView";
import { OutcomeStageView } from "./OutcomeStageView";
import { SummaryStageView } from "./SummaryStageView";
import { CompletedStageView } from "./CompletedStageView";
import { useRouter } from "next/navigation";
import { settingsRepository } from "@/lib/repositories/SettingsRepository";

export interface ScenarioStageRendererProps {
  isTamil?: boolean;
  preferredLanguage?: string;
}

export const ScenarioStageRenderer: React.FC<ScenarioStageRendererProps> = ({
  isTamil = false,
  preferredLanguage = isTamil ? "ta" : "en",
}) => {
  const router = useRouter();
  const osReducedMotion = useReducedMotion();
  const appSettings = settingsRepository.getSettings();
  const shouldReduceMotion = osReducedMotion || appSettings.reducedMotion;

  const {
    scenario,
    state,
    currentStage,
    selectChoice,
    submitChoice,
    retry,
    transitionToStage,
    toggleBookmark,
    completeScenario,
  } = useScenarioEngine();

  if (!scenario || !state || !currentStage) {
    return null;
  }

  const activeStageKey = state.isCompleted ? "completed" : currentStage.localStageId;

  const getTransitionVariants = () => {
    if (shouldReduceMotion) {
      return {
        initial: { opacity: 0 },
        animate: { opacity: 1 },
        exit: { opacity: 0 },
      };
    }

    if (activeStageKey === "completed") {
      return {
        initial: { y: 40, scale: 0.96, opacity: 0 },
        animate: { y: 0, scale: 1, opacity: 1 },
        exit: { opacity: 0 },
      };
    }

    return {
      initial: { x: 30, opacity: 0 },
      animate: { x: 0, opacity: 1 },
      exit: { x: -30, opacity: 0 },
    };
  };

  const variants = getTransitionVariants();

  const renderStageContent = () => {
    if (state.isCompleted || currentStage.localStageId === "completed") {
      return (
        <CompletedStageView
          scenario={scenario}
          totalEarnedXp={state.earnedXp}
          onReturnToCategory={() => router.push(`/learn/${scenario.categoryId}`)}
          isTamil={isTamil}
        />
      );
    }

    switch (currentStage.type) {
      case "CONTEXT":
        return (
          <ContextStageView
            stage={currentStage}
            selectedChoiceId={state.selectedChoiceId}
            exploredChoiceIds={state.exploredChoiceIds}
            onSelectChoice={selectChoice}
            onSubmitAnswer={submitChoice}
            isTamil={isTamil}
            preferredLanguage={preferredLanguage}
          />
        );

      case "OUTCOME":
        return (
          <OutcomeStageView
            stage={currentStage}
            onContinue={() => {
              const nextId = currentStage.choices[0]?.nextStageId || "final_summary";
              transitionToStage(nextId);
            }}
            onRetry={retry}
            isTamil={isTamil}
            preferredLanguage={preferredLanguage}
          />
        );

      case "SUMMARY":
        return (
          <SummaryStageView
            summary={scenario.summary}
            isBookmarked={state.isBookmarked}
            onToggleBookmark={toggleBookmark}
            onCompleteModule={completeScenario}
            isTamil={isTamil}
          />
        );

      default:
        return null;
    }
  };

  return (
    <AnimatePresence mode="wait">
      <motion.div
        key={activeStageKey}
        initial={variants.initial}
        animate={variants.animate}
        exit={variants.exit}
        transition={{ duration: shouldReduceMotion ? 0.01 : 0.3, ease: "easeInOut" }}
        className="w-full"
      >
        {renderStageContent()}
      </motion.div>
    </AnimatePresence>
  );
};
