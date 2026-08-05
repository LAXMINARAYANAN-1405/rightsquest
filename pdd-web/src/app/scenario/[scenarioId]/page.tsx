"use client";

import React from "react";
import { useParams } from "next/navigation";
import { ScenarioProvider } from "@/context/ScenarioContext";
import { ScenarioPlayerContainer } from "@/components/scenario/ScenarioPlayerContainer";
import ProtectedRoute from "@/components/common/ProtectedRoute";

export default function ScenarioPlayerPage() {
  const params = useParams();
  const scenarioId = (params?.scenarioId as string) || "";

  return (
    <ProtectedRoute>
      <ScenarioProvider scenarioId={scenarioId}>
        <ScenarioPlayerContainer />
      </ScenarioProvider>
    </ProtectedRoute>
  );
}
