"use client";

import React, { useState, useEffect, useMemo, useContext } from "react";
import { LEGAL_FACTS } from "@/data/seed/legalFacts";
import { SCENARIOS_METADATA } from "@/data/seed/scenarios";
import { BookmarkService, SavedSummaryRecord } from "@/lib/bookmarks/bookmarkService";
import { AuthContext } from "@/context/AuthContext";
import { PageHeader } from "@/components/common/PageHeader";
import { LibraryTabs, LibraryTabType } from "@/components/library/LibraryTabs";
import { LibrarySearchBar } from "@/components/library/LibrarySearchBar";
import { CategoryFilter } from "@/components/library/CategoryFilter";
import { LegalFactCard } from "@/components/library/LegalFactCard";
import { SavedSummaryCard } from "@/components/library/SavedSummaryCard";
import { DeleteSummaryDialog } from "@/components/library/DeleteSummaryDialog";
import { LibraryEmptyState } from "@/components/library/LibraryEmptyState";

export default function LibraryPage() {
  const auth = useContext(AuthContext);
  const userProfile = auth?.userProfile;
  const preferredLanguage = userProfile?.preferredLanguage || "en";
  const isTamil = preferredLanguage === "ta";
  const userId = auth?.user?.uid;

  // Active Tab State: 'facts' | 'summaries'
  const [activeTab, setActiveTab] = useState<LibraryTabType>("facts");

  // Tab 1 States: Search & Category Filter
  const [factsSearch, setFactsSearch] = useState("");
  const [selectedCategory, setSelectedCategory] = useState("all");

  // Tab 2 States: Saved Summaries, Search & Delete Modal
  const [savedSummaries, setSavedSummaries] = useState<SavedSummaryRecord[]>([]);
  const [summariesSearch, setSummariesSearch] = useState("");
  const [deletingRecord, setDeletingRecord] = useState<SavedSummaryRecord | null>(null);

  // Sync saved summaries on mount, tab switch, or user change
  useEffect(() => {
    setSavedSummaries(BookmarkService.getSavedSummaries());

    if (userId) {
      BookmarkService.syncFromFirestore(userId).then((synced) => {
        setSavedSummaries(synced);
      });
    }
  }, [userId, activeTab]);

  // Memoized Filtered Legal Facts (Tab 1)
  const filteredFacts = useMemo(() => {
    return LEGAL_FACTS.filter((fact) => {
      // 1. Category Filter
      if (selectedCategory !== "all" && fact.categoryId !== selectedCategory) {
        return false;
      }
      // 2. Search Query Filter
      if (!factsSearch.trim()) return true;
      const query = factsSearch.toLowerCase();
      return (
        fact.textEn.toLowerCase().includes(query) ||
        fact.textTa.toLowerCase().includes(query) ||
        (fact.sourceEn && fact.sourceEn.toLowerCase().includes(query)) ||
        (fact.sourceTa && fact.sourceTa.toLowerCase().includes(query))
      );
    });
  }, [selectedCategory, factsSearch]);

  // Memoized Filtered Saved Summaries (Tab 2)
  const filteredSummaries = useMemo(() => {
    return savedSummaries.filter((record) => {
      // 1. Category Filter
      if (selectedCategory !== "all") {
        const scenarioMeta = SCENARIOS_METADATA.find((s) => s.id === record.scenarioId);
        if (scenarioMeta && scenarioMeta.categoryId !== selectedCategory) {
          return false;
        }
      }

      // 2. Search Query Filter
      if (!summariesSearch.trim()) return true;
      const query = summariesSearch.toLowerCase();
      const summary = record.summary;
      return (
        summary.situationEn.toLowerCase().includes(query) ||
        summary.situationTa.toLowerCase().includes(query) ||
        summary.actionsEn.some((a) => a.toLowerCase().includes(query)) ||
        summary.actionsTa.some((a) => a.toLowerCase().includes(query)) ||
        summary.documentsEn.some((d) => d.toLowerCase().includes(query)) ||
        summary.documentsTa.some((d) => d.toLowerCase().includes(query))
      );
    });
  }, [savedSummaries, summariesSearch, selectedCategory]);

  // Delete Summary Action Handler
  const handleConfirmDelete = async (scenarioId: string) => {
    const updated = await BookmarkService.deleteSummary(scenarioId, userId);
    setSavedSummaries(updated);
    setDeletingRecord(null);
  };

  return (
    <div className="min-h-screen pb-16">
      <div className="max-w-6xl mx-auto px-4 sm:px-6 pt-4">
        {/* Page Header */}
        <PageHeader
          title={isTamil ? "சட்ட நூலகம்" : "Legal Library"}
          description={
            isTamil
              ? "அத்தியாவசிய சட்ட விதிகள் மற்றும் உங்கள் சேமிக்கப்பட்ட சுருக்கங்களை ஆராயுங்கள்."
              : "Access documented statutory legal provisions and your saved scenario summaries."
          }
        />

        {/* Library Tab Switcher */}
        <LibraryTabs
          activeTab={activeTab}
          onTabChange={setActiveTab}
          factsCount={LEGAL_FACTS.length}
          summariesCount={savedSummaries.length}
          isTamil={isTamil}
        />

        {/* TAB 1: LEGAL FACTS VIEW */}
        {activeTab === "facts" && (
          <div className="space-y-6">
            {/* Search & Category Filter Toolbar */}
            <div className="space-y-4">
              <LibrarySearchBar
                value={factsSearch}
                onChange={setFactsSearch}
                placeholderEn="Search legal facts, section rules, or keywords..."
                placeholderTa="சட்ட விதிகள் அல்லது பிரிவுகளைத் தேடுங்கள்..."
                isTamil={isTamil}
              />

              <CategoryFilter
                selectedCategory={selectedCategory}
                onSelectCategory={setSelectedCategory}
                isTamil={isTamil}
              />
            </div>

            {/* Grid of Legal Fact Cards */}
            {filteredFacts.length > 0 ? (
              <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                {filteredFacts.map((fact) => (
                  <LegalFactCard
                    key={fact.id}
                    fact={fact}
                    isTamil={isTamil}
                    preferredLanguage={preferredLanguage}
                  />
                ))}
              </div>
            ) : (
              <LibraryEmptyState
                titleEn="No Legal Facts Found"
                titleTa="சட்ட விதிகள் எதுவும் கிடைக்கவில்லை"
                descriptionEn="No statutory legal facts match your current search query or category filter."
                descriptionTa="உங்கள் தேடலுக்கு ஏற்ற சட்ட விதிகள் எதுவும் அமைப்பில் காணப்படவில்லை."
                icon="🔍"
                onClearFilters={() => {
                  setFactsSearch("");
                  setSelectedCategory("all");
                }}
                isTamil={isTamil}
              />
            )}
          </div>
        )}

        {/* TAB 2: SAVED SUMMARIES VIEW */}
        {activeTab === "summaries" && (
          <div className="space-y-6">
            {/* Search & Category Toolbar for Saved Summaries */}
            {savedSummaries.length > 0 && (
              <div className="space-y-4 mb-4">
                <LibrarySearchBar
                  value={summariesSearch}
                  onChange={setSummariesSearch}
                  placeholderEn="Search saved summaries or action steps..."
                  placeholderTa="சேமிக்கப்பட்ட சுருக்கங்களைத் தேடுங்கள்..."
                  isTamil={isTamil}
                />

                <CategoryFilter
                  selectedCategory={selectedCategory}
                  onSelectCategory={setSelectedCategory}
                  isTamil={isTamil}
                />
              </div>
            )}

            {/* Grid of Saved Summary Cards */}
            {filteredSummaries.length > 0 ? (
              <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                {filteredSummaries.map((record) => (
                  <SavedSummaryCard
                    key={record.id}
                    record={record}
                    onDeleteRequest={setDeletingRecord}
                    isTamil={isTamil}
                    preferredLanguage={preferredLanguage}
                  />
                ))}
              </div>
            ) : savedSummaries.length === 0 ? (
              <LibraryEmptyState
                titleEn="No Saved Summaries Yet"
                titleTa="சேமிக்கப்பட்ட சுருக்கங்கள் இல்லை"
                descriptionEn="You haven't bookmarked any scenario summaries yet. Play legal scenarios and bookmark key recaps to build your personal library!"
                descriptionTa="நீங்கள் இதுவரை எந்த சட்ட சுருக்கத்தையும் சேமிக்கவில்லை. காட்சிகளை விளையாடி புக்மார்க் செய்யுங்கள்!"
                icon="📚"
                isTamil={isTamil}
              />
            ) : (
              <LibraryEmptyState
                titleEn="No Matching Summaries"
                titleTa="பொருந்தும் சுருக்கங்கள் இல்லை"
                descriptionEn="No saved summaries match your current search filter or category selection."
                descriptionTa="உங்கள் தேடல் அல்லது பிரிவுக்கு பொருந்தும் சேமிக்கப்பட்ட சுருக்கங்கள் எதுவுமில்லை."
                icon="🔍"
                onClearFilters={() => {
                  setSummariesSearch("");
                  setSelectedCategory("all");
                }}
                isTamil={isTamil}
              />
            )}
          </div>
        )}

        {/* Delete Confirmation Modal */}
        <DeleteSummaryDialog
          isOpen={!!deletingRecord}
          record={deletingRecord}
          onConfirmDelete={handleConfirmDelete}
          onCancel={() => setDeletingRecord(null)}
          isTamil={isTamil}
        />
      </div>
    </div>
  );
}
