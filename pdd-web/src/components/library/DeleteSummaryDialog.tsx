"use client";

import React, { useState } from "react";
import { SavedSummaryRecord } from "@/lib/bookmarks/bookmarkService";

export interface DeleteSummaryDialogProps {
  isOpen: boolean;
  record: SavedSummaryRecord | null;
  onConfirmDelete: (scenarioId: string) => Promise<void>;
  onCancel: () => void;
  isTamil?: boolean;
}

export const DeleteSummaryDialog: React.FC<DeleteSummaryDialogProps> = ({
  isOpen,
  record,
  onConfirmDelete,
  onCancel,
  isTamil = false,
}) => {
  const [isDeleting, setIsDeleting] = useState(false);

  if (!isOpen || !record) return null;

  const handleConfirm = async () => {
    setIsDeleting(true);
    try {
      await onConfirmDelete(record.scenarioId);
    } finally {
      setIsDeleting(false);
    }
  };

  const title = isTamil ? record.summary.situationTa : record.summary.situationEn;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/70 backdrop-blur-sm p-4">
      <div className="w-full max-w-sm rounded-2xl border border-white/10 bg-[#121714] p-6 text-center shadow-2xl">
        <div className="mx-auto mb-3 flex h-14 w-14 items-center justify-center rounded-2xl bg-red-500/15 text-2xl text-red-400 border border-red-500/30">
          🗑️
        </div>

        <h3 className="text-lg font-bold text-white mb-2">
          {isTamil ? "சுருக்கத்தை அகற்றவா?" : "Remove Saved Summary?"}
        </h3>

        <p className="text-xs text-gray-300 mb-6 leading-relaxed">
          {isTamil
            ? `'${title}' சுருக்கத்தை உங்கள் புக்மார்க்குகளிலிருந்து அகற்ற விரும்புகிறீர்களா?`
            : `Are you sure you want to remove '${title}' from your saved summaries?`}
        </p>

        <div className="flex gap-3">
          <button
            onClick={onCancel}
            disabled={isDeleting}
            className="flex-1 rounded-xl border border-white/20 bg-white/5 py-2.5 text-xs font-semibold text-white hover:bg-white/10"
          >
            {isTamil ? "இரத்து செய்ய" : "Cancel"}
          </button>
          <button
            onClick={handleConfirm}
            disabled={isDeleting}
            className="flex-1 rounded-xl bg-red-500 py-2.5 text-xs font-bold text-white hover:bg-red-600 transition-all"
          >
            {isDeleting
              ? isTamil ? "அகற்றப்படுகிறது..." : "Removing..."
              : isTamil ? "அகற்று" : "Yes, Remove"}
          </button>
        </div>
      </div>
    </div>
  );
};
