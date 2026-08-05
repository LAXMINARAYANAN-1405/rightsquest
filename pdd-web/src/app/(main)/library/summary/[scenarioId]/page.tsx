"use client";

import React, { useState, useEffect, useContext } from "react";
import Link from "next/link";
import { useParams, useRouter } from "next/navigation";
import { BookmarkService, SavedSummaryRecord } from "@/lib/bookmarks/bookmarkService";
import { scenarioRepository } from "@/lib/scenario/scenarioRepository";
import { SCENARIOS_METADATA } from "@/data/seed/scenarios";
import { LAW_CATEGORIES } from "@/data/seed/categories";
import { LEGAL_FACTS } from "@/data/seed/legalFacts";
import { AuthContext } from "@/context/AuthContext";
import { DeleteSummaryDialog } from "@/components/library/DeleteSummaryDialog";
import { getLocalizedText, getLocalizedList } from "@/utils/language";

export default function SavedSummaryReaderPage() {
  const params = useParams();
  const router = useRouter();
  const scenarioId = (params?.scenarioId as string) || "";

  const auth = useContext(AuthContext);
  const userProfile = auth?.userProfile;
  const preferredLanguage = userProfile?.preferredLanguage || "en";
  const isTamil = preferredLanguage === "ta";
  const userId = auth?.user?.uid;

  const [record, setRecord] = useState<SavedSummaryRecord | null>(null);
  const [showDeleteModal, setShowDeleteModal] = useState(false);

  // Load saved summary record or fallback from repository
  useEffect(() => {
    const savedList = BookmarkService.getSavedSummaries();
    const found = savedList.find((r) => r.scenarioId === scenarioId);

    if (found) {
      setRecord(found);
    } else {
      // Fallback: load scenario data from repository
      const sc = scenarioRepository.getScenarioById(scenarioId);
      if (sc) {
        setRecord({
          id: sc.id,
          scenarioId: sc.id,
          date: new Date().toISOString(),
          status: "SUCCESS",
          summary: sc.summary,
        });
      }
    }

    if (userId) {
      BookmarkService.syncFromFirestore(userId).then((synced) => {
        const remoteFound = synced.find((r) => r.scenarioId === scenarioId);
        if (remoteFound) setRecord(remoteFound);
      });
    }
  }, [scenarioId, userId]);

  if (!record) {
    return (
      <div className="min-h-screen flex items-center justify-center p-6 text-center">
        <div className="rounded-2xl border border-white/10 bg-[#121714] p-8 max-w-md w-full">
          <div className="text-4xl mb-3">📚</div>
          <h2 className="text-xl font-bold text-white mb-2">
            {isTamil ? "சுருக்கம் காணப்படவில்லை" : "Summary Not Found"}
          </h2>
          <p className="text-xs text-gray-400 mb-6">
            {isTamil
              ? `தேடப்பட்ட '${scenarioId}' சேமிக்கப்பட்ட சுருக்கம் அமைப்பில் காணப்படவில்லை.`
              : `The requested saved summary '${scenarioId}' could not be loaded.`}
          </p>
          <Link
            href="/library"
            className="inline-flex items-center justify-center gap-2 rounded-xl bg-[#22C55E] px-5 py-2.5 text-xs font-bold text-black hover:bg-[#16A34A] transition-all"
          >
            <span>{isTamil ? "← நூலகத்திற்குத் திரும்ப" : "← Back to Library"}</span>
          </Link>
        </div>
      </div>
    );
  }

  // Lookup scenario & category metadata
  const summary = record.summary;
  const scenarioMeta = SCENARIOS_METADATA.find((s) => s.id === record.scenarioId);
  const category = scenarioMeta
    ? LAW_CATEGORIES.find((c) => c.id === scenarioMeta.categoryId)
    : null;

  const categoryFacts = category
    ? LEGAL_FACTS.filter((f) => f.categoryId === category.id)
    : [];

  const categoryTitleContent = category
    ? getLocalizedText(category.titleEn, category.titleTa, preferredLanguage)
    : null;

  const titleContent = getLocalizedText(
    scenarioMeta?.titleEn || summary.situationEn,
    scenarioMeta?.titleTa || summary.situationTa,
    preferredLanguage
  );

  const descContent = getLocalizedText(
    scenarioMeta?.descriptionEn || summary.situationEn,
    scenarioMeta?.descriptionTa || summary.situationTa,
    preferredLanguage
  );

  const actionItems = getLocalizedList(summary.actionsEn, summary.actionsTa, preferredLanguage);
  const docItems = getLocalizedList(summary.documentsEn, summary.documentsTa, preferredLanguage);

  const formattedDate = new Date(record.date).toLocaleDateString(
    isTamil ? "ta-IN" : "en-US",
    {
      year: "numeric",
      month: "long",
      day: "numeric",
    }
  );

  const handleDeleteConfirmed = async () => {
    await BookmarkService.deleteSummary(scenarioId, userId);
    setShowDeleteModal(false);
    router.push("/library");
  };

  return (
    <div className="min-h-screen pb-20">
      <div className="max-w-4xl mx-auto px-4 sm:px-6 pt-4 space-y-6">
        {/* Top Back Navigation Bar */}
        <div className="flex items-center justify-between">
          <Link
            href="/library"
            className="inline-flex items-center gap-2 rounded-xl border border-white/10 bg-[#121714] px-4 py-2 text-xs sm:text-sm font-semibold text-gray-300 hover:border-[#22C55E]/50 hover:text-white transition-all"
          >
            <span>←</span>
            <span>{isTamil ? "நூலகத்திற்குத் திரும்ப" : "Back to Library"}</span>
          </Link>

          <span className="text-xs text-amber-400 font-bold border border-amber-500/30 bg-amber-500/10 px-3 py-1 rounded-full">
            📚 {isTamil ? "சேமிக்கப்பட்ட சுருக்கம்" : "Saved Summary"}
          </span>
        </div>

        {/* Header Card */}
        <div className="rounded-2xl border border-white/10 bg-[#121714] p-6 sm:p-8 shadow-xl space-y-4">
          <div className="flex flex-wrap items-center justify-between gap-3 border-b border-white/10 pb-4">
            {category && categoryTitleContent && (
              <div className="inline-flex items-center gap-2 rounded-full border border-white/10 bg-white/5 px-3 py-1 text-xs font-semibold text-gray-300">
                <span>{category.icon}</span>
                <span>{categoryTitleContent.primary}</span>
                {categoryTitleContent.secondary && (
                  <span className="text-gray-400">/ {categoryTitleContent.secondary}</span>
                )}
                <span>•</span>
                <span className="text-[#22C55E]">{category.level}</span>
              </div>
            )}

            <span className="text-xs text-gray-400 font-medium">
              {isTamil ? "சேமிக்கப்பட்ட தேதி:" : "Saved Date:"} <span className="text-gray-200 font-semibold">{formattedDate}</span>
            </span>
          </div>

          <h1 className="text-2xl sm:text-3xl font-extrabold text-white">
            {titleContent.primary}
          </h1>
          {titleContent.secondary && (
            <h2 className="text-sm sm:text-base text-gray-400 font-medium">
              {titleContent.secondary}
            </h2>
          )}

          <p className="text-xs sm:text-sm text-gray-300 leading-relaxed">
            {descContent.primary}
          </p>
          {descContent.secondary && (
            <p className="text-xs text-gray-400 italic">
              {descContent.secondary}
            </p>
          )}
        </div>

        {/* Statutory Learning & Correct Legal Decision Recap */}
        <div className="rounded-2xl border border-blue-500/30 bg-blue-500/10 p-5 sm:p-6 text-blue-200 space-y-2 shadow-lg">
          <span className="font-bold text-sm block text-blue-300">
            💡 {isTamil ? "சட்டக் கற்றல் குறிப்பு & சரியான நடவடிக்கை:" : "Statutory Learning Note & Correct Decision:"}
          </span>
          <p className="text-xs sm:text-sm leading-relaxed">
            {isTamil
              ? "சட்டப்பூர்வ உரிமைகளை சுட்டிக்காட்டி எழுத்துப்பூர்வ ஆவணங்களை கோருவது நியாயமற்ற இழப்புகள் மற்றும் சுரண்டல்களைத் தவிர்க்கிறது."
              : "Demanding written receipts, maintaining bills, and citing relevant statutory provisions protects your rights under the law."}
          </p>
        </div>

        {/* Recommended Action Steps Checklist */}
        <div className="rounded-2xl border border-white/10 bg-[#121714] p-6 shadow-xl space-y-4">
          <h3 className="text-xs font-extrabold uppercase tracking-wider text-[#22C55E]">
            {isTamil ? "செய்ய வேண்டிய நடவடிக்கைகள்" : "Recommended Key Action Steps"}
          </h3>

          <ul className="space-y-3">
            {actionItems.map((item, idx) => (
              <li key={idx} className="flex items-start gap-3 text-xs sm:text-sm text-gray-200">
                <span className="flex h-5 w-5 shrink-0 items-center justify-center rounded-full bg-[#22C55E]/15 text-[10px] text-[#22C55E] font-bold">
                  ✓
                </span>
                <div>
                  <span>{item.primary}</span>
                  {item.secondary && (
                    <span className="block text-xs text-gray-400 font-normal mt-0.5">
                      {item.secondary}
                    </span>
                  )}
                </div>
              </li>
            ))}
          </ul>
        </div>

        {/* Required Documents & Evidence */}
        <div className="rounded-2xl border border-white/10 bg-[#121714] p-6 shadow-xl space-y-4">
          <h3 className="text-xs font-extrabold uppercase tracking-wider text-blue-400">
            {isTamil ? "தேவையான ஆதாரங்கள் & சட்டச் சான்றுகள்" : "Required Proof & Documents"}
          </h3>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            {docItems.map((item, idx) => (
              <div
                key={idx}
                className="flex items-center gap-3 rounded-xl border border-white/10 bg-white/5 p-3.5 text-xs font-medium text-gray-200"
              >
                <span className="text-xl">📄</span>
                <div>
                  <span>{item.primary}</span>
                  {item.secondary && (
                    <span className="block text-[11px] text-gray-400 font-normal">
                      {item.secondary}
                    </span>
                  )}
                </div>
              </div>
            ))}
          </div>
        </div>

        {/* Statutory Legal Provisions Citations */}
        {categoryFacts.length > 0 && (
          <div className="rounded-2xl border border-white/10 bg-[#121714] p-6 shadow-xl space-y-4">
            <h3 className="text-xs font-extrabold uppercase tracking-wider text-amber-400">
              {isTamil ? "சட்டப் பிரிவுகள் & குறிப்புகள்" : "Statutory Citations & Legal Provisions"}
            </h3>

            <div className="space-y-3">
              {categoryFacts.slice(0, 3).map((fact) => {
                const factText = getLocalizedText(fact.textEn, fact.textTa, preferredLanguage);
                const factSource = getLocalizedText(fact.sourceEn || "", fact.sourceTa || "", preferredLanguage);

                return (
                  <div key={fact.id} className="rounded-xl border border-white/5 bg-black/40 p-4 space-y-1.5">
                    {factSource.primary && (
                      <div className="flex items-center justify-between text-[11px] text-amber-400 font-bold">
                        <span>
                          ⚖️ {factSource.primary}
                          {factSource.secondary && ` / ${factSource.secondary}`}
                        </span>
                      </div>
                    )}
                    <p className="text-xs text-gray-300 leading-relaxed">
                      {factText.primary}
                    </p>
                    {factText.secondary && (
                      <p className="text-xs text-gray-400 italic">
                        {factText.secondary}
                      </p>
                    )}
                  </div>
                );
              })}
            </div>
          </div>
        )}

        {/* Bottom Actions Bar */}
        <div className="sticky bottom-4 rounded-2xl border border-white/10 bg-[#121714]/95 backdrop-blur-md p-4 shadow-2xl flex flex-col sm:flex-row gap-3">
          {/* Replay Scenario CTA */}
          <Link
            href={`/scenario/${record.scenarioId}`}
            className="flex-1 inline-flex items-center justify-center gap-2 rounded-xl bg-[#22C55E] py-3.5 px-6 text-xs sm:text-sm font-extrabold text-black shadow-lg shadow-[#22C55E]/20 hover:bg-[#16A34A] transition-all"
          >
            <span>🔄</span>
            <span>{isTamil ? "காட்சியை மீண்டும் விளையாடுக" : "Replay Scenario"}</span>
          </Link>

          {/* Delete Summary Button */}
          <button
            onClick={() => setShowDeleteModal(true)}
            className="inline-flex items-center justify-center gap-2 rounded-xl border border-red-500/30 bg-red-500/10 py-3.5 px-5 text-xs sm:text-sm font-bold text-red-400 hover:bg-red-500 hover:text-white transition-all"
          >
            <span>🗑️</span>
            <span>{isTamil ? "சுருக்கத்தை அழி" : "Delete Summary"}</span>
          </button>

          {/* Back to Library Button */}
          <Link
            href="/library"
            className="inline-flex items-center justify-center gap-2 rounded-xl border border-white/20 bg-white/5 py-3.5 px-5 text-xs sm:text-sm font-semibold text-white hover:bg-white/10 transition-all"
          >
            <span>{isTamil ? "← நூலகம்" : "← Back to Library"}</span>
          </Link>
        </div>
      </div>

      {/* Delete Confirmation Modal */}
      <DeleteSummaryDialog
        isOpen={showDeleteModal}
        record={record}
        onConfirmDelete={handleDeleteConfirmed}
        onCancel={() => setShowDeleteModal(false)}
        isTamil={isTamil}
      />
    </div>
  );
}
