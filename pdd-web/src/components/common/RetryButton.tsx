"use client";

import React, { useState } from "react";

export interface RetryButtonProps {
  onRetry: () => Promise<void> | void;
  labelEn?: string;
  labelTa?: string;
  isTamil?: boolean;
}

export const RetryButton: React.FC<RetryButtonProps> = ({
  onRetry,
  labelEn = "Retry Action",
  labelTa = "மீண்டும் முயற்சி செய்",
  isTamil = false,
}) => {
  const [isLoading, setIsLoading] = useState(false);

  const handleClick = async () => {
    setIsLoading(true);
    try {
      await onRetry();
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <button
      onClick={handleClick}
      disabled={isLoading}
      className="inline-flex items-center justify-center gap-2 rounded-xl bg-amber-500 px-4 py-2 text-xs font-bold text-black hover:bg-amber-600 transition-all disabled:opacity-50"
    >
      <span>🔄</span>
      <span>{isLoading ? (isTamil ? "முயற்சிக்கிறது..." : "Retrying...") : isTamil ? labelTa : labelEn}</span>
    </button>
  );
};
