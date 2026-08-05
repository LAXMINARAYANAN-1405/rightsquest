"use client";

import React, { createContext, useState, useEffect, ReactNode, useContext } from "react";
import { Scenario, ScenarioEngineState, ScenarioStage } from "@/lib/scenario/types";
import { scenarioRepository } from "@/lib/scenario/scenarioRepository";
import { ScenarioEngine } from "@/lib/scenario/scenarioEngine";
import { ScenarioStateMachine } from "@/lib/scenario/scenarioStateMachine";
import { AuthContext } from "./AuthContext";

export interface ScenarioContextType {
  scenario: Scenario | null;
  state: ScenarioEngineState | null;
  currentStage: ScenarioStage | null;
  isLoading: boolean;
  error: string | null;
  selectChoice: (choiceId: string) => void;
  submitChoice: () => void;
  retry: () => void;
  transitionToStage: (targetStageId: string) => void;
  toggleBookmark: () => Promise<void>;
  completeScenario: () => Promise<void>;
}

export const ScenarioContext = createContext<ScenarioContextType | undefined>(undefined);

interface ScenarioProviderProps {
  scenarioId: string;
  children: ReactNode;
}

export const ScenarioProvider: React.FC<ScenarioProviderProps> = ({
  scenarioId,
  children,
}) => {
  const auth = useContext(AuthContext);
  const userId = auth?.user?.uid;

  const [scenario, setScenario] = useState<Scenario | null>(null);
  const [state, setState] = useState<ScenarioEngineState | null>(null);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    setIsLoading(true);
    setError(null);

    const loadedScenario = scenarioRepository.getScenarioById(scenarioId);
    if (!loadedScenario) {
      setError(`Scenario '${scenarioId}' not found.`);
      setScenario(null);
      setState(null);
      setIsLoading(false);
      return;
    }

    const validation = ScenarioStateMachine.validateStateGraph(loadedScenario);
    if (!validation.valid) {
      console.warn(`Scenario graph validation issues for '${scenarioId}':`, validation.errors);
    }

    const initialState = ScenarioEngine.initEngineState(scenarioId);
    setScenario(loadedScenario);
    setState(initialState);
    setIsLoading(false);
  }, [scenarioId]);

  const selectChoiceHandler = (choiceId: string) => {
    if (!state) return;
    const newState = ScenarioEngine.selectChoice(state, choiceId);
    setState(newState);
  };

  const submitChoiceHandler = () => {
    if (!state || !scenario) return;
    const newState = ScenarioEngine.submitChoice(state, scenario);
    setState(newState);
  };

  const retryHandler = () => {
    if (!state) return;
    const newState = ScenarioEngine.retry(state);
    setState(newState);
  };

  const transitionToStageHandler = (targetStageId: string) => {
    if (!state || !scenario) return;
    const newState = ScenarioEngine.transitionToStage(state, targetStageId, scenario);
    setState(newState);
  };

  const toggleBookmarkHandler = async () => {
    if (!state || !scenario) return;
    const newState = await ScenarioEngine.handleBookmark(state, scenario, userId);
    setState(newState);
  };

  const completeScenarioHandler = async () => {
    if (!state || !scenario) return;
    const newState = await ScenarioEngine.completeScenarioWorkflow(state, scenario, userId);
    setState(newState);
    if (auth?.refreshUserProfile) {
      await auth.refreshUserProfile();
    }
  };

  const currentStage =
    state && scenario ? ScenarioStateMachine.getCurrentStage(state, scenario) : null;

  const value: ScenarioContextType = {
    scenario,
    state,
    currentStage,
    isLoading,
    error,
    selectChoice: selectChoiceHandler,
    submitChoice: submitChoiceHandler,
    retry: retryHandler,
    transitionToStage: transitionToStageHandler,
    toggleBookmark: toggleBookmarkHandler,
    completeScenario: completeScenarioHandler,
  };

  return <ScenarioContext.Provider value={value}>{children}</ScenarioContext.Provider>;
};
