"use client";

import React from "react";
import { RetryButton } from "./RetryButton";

export interface NetworkErrorProps {
  onRetry?: () => Promise<void> | void;
  isTamil?: boolean;
}

export const NetworkError: React.FC<NetworkErrorProps> = ({
  onRetry,
  isTamil = false,
}) => {
  return (
    <div className="rounded-2xl border border-red-500/30 bg-[#121714] p-8 text-center my-6 shadow-xl">
      <div className="mx-auto mb-3 flex h-14 w-14 items-center justify-center rounded-2xl bg-red-500/15 text-2xl text-red-400 border border-red-500/30">
        📡
      </div>

      <h3 className="text-base sm:text-lg font-bold text-white mb-1">
        {isTamil ? "இணைய இணைப்பு தோல்வியடைந்தது" : "Network Connection Issue"}
      </h3>

      <p className="text-xs sm:text-sm text-gray-400 max-w-md mx-auto mb-5 leading-relaxed">
        {isTamil
          ? "இணைய இணைப்பு கிடைக்கவில்லை. உள்ளூர் தரவு காட்டப்படுகிறது."
          : "Unable to connect to RightsQuest cloud services. Showing cached offline data."}
      </p>

      {onRetry && <RetryButton onRetry={onRetry} isTamil={isTamil} />}
    </div>
  );
};
