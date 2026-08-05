"use client";

import React, { useState, useEffect } from "react";
import { syncManager, SyncStatus } from "@/lib/sync/SyncManager";

export const OfflineBanner: React.FC = () => {
  const [syncStatus, setSyncStatus] = useState<SyncStatus>({
    state: "IDLE",
    pendingCount: 0,
  });

  useEffect(() => {
    const unsubscribe = syncManager.onSyncStatusChange((status) => {
      setSyncStatus(status);
    });

    return () => unsubscribe();
  }, []);

  if (syncStatus.state === "IDLE") return null;

  if (syncStatus.state === "OFFLINE") {
    return (
      <div className="fixed top-0 left-0 right-0 z-50 bg-amber-500 text-black px-4 py-1.5 text-center text-xs font-bold shadow-md flex items-center justify-center gap-2">
        <span>⚡</span>
        <span>Offline Mode Active – Playing from cached local seed data</span>
      </div>
    );
  }

  if (syncStatus.state === "SYNCING") {
    return (
      <div className="fixed top-0 left-0 right-0 z-50 bg-[#22C55E] text-black px-4 py-1.5 text-center text-xs font-bold shadow-md flex items-center justify-center gap-2">
        <span>🔄</span>
        <span>Synchronizing data with Cloud Firestore...</span>
      </div>
    );
  }

  if (syncStatus.state === "ERROR") {
    return (
      <div className="fixed top-0 left-0 right-0 z-50 bg-red-600 text-white px-4 py-1.5 text-center text-xs font-bold shadow-md flex items-center justify-center gap-2">
        <span>⚠️</span>
        <span>Sync Error: {syncStatus.error || "Network error during sync"}</span>
      </div>
    );
  }

  return null;
};
