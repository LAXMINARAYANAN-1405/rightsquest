"use client";

import { useContext } from "react";
import { ScenarioContext, ScenarioContextType } from "@/context/ScenarioContext";

export const useScenarioEngine = (): ScenarioContextType => {
  const context = useContext(ScenarioContext);
  if (!context) {
    throw new Error("useScenarioEngine must be used within a ScenarioProvider");
  }
  return context;
};
