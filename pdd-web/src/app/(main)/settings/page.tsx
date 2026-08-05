"use client";

import React, { useState, useEffect, useContext } from "react";
import { AuthContext } from "@/context/AuthContext";
import { PageHeader } from "@/components/common/PageHeader";
import { XpCalculator } from "@/lib/progress/xpCalculator";
import { progressService } from "@/services/progressService";
import { BookmarkService } from "@/lib/bookmarks/bookmarkService";
import { settingsRepository } from "@/lib/repositories/SettingsRepository";
import { syncManager, SyncStatus } from "@/lib/sync/SyncManager";

export default function SettingsPage() {
  const auth = useContext(AuthContext);
  const user = auth?.user;
  const userProfile = auth?.userProfile;
  const preferredLanguage = userProfile?.preferredLanguage || "en";
  const isTamil = preferredLanguage === "ta";
  const userId = user?.uid;

  // Preferences State
  const initialLang: "en" | "ta" | "both" =
    preferredLanguage === "ta" ? "ta" : preferredLanguage === "both" ? "both" : "en";
  const [language, setLanguage] = useState<"en" | "ta" | "both">(initialLang);
  const [theme, setTheme] = useState<"dark" | "light" | "system">("dark");
  const [reducedMotion, setReducedMotion] = useState<boolean>(false);
  const [largerText, setLargerText] = useState<boolean>(false);
  const [highContrast, setHighContrast] = useState<boolean>(false);

  // Status & Modal states
  const [isSyncing, setIsSyncing] = useState(false);
  const [syncStatusText, setSyncStatusText] = useState<string | null>(null);
  const [showPrivacyModal, setShowPrivacyModal] = useState(false);
  const [showTermsModal, setShowTermsModal] = useState(false);

  useEffect(() => {
    setLanguage(
      preferredLanguage === "ta"
        ? "ta"
        : preferredLanguage === "both"
        ? "both"
        : "en"
    );
  }, [preferredLanguage]);

  // Load preferences from SettingsRepository on mount and subscribe to SyncManager status
  useEffect(() => {
    const settings = settingsRepository.getSettings();
    setTheme(settings.theme);
    setReducedMotion(settings.reducedMotion);
    setLargerText(settings.largerText);
    setHighContrast(settings.highContrast);

    const unsubscribe = syncManager.onSyncStatusChange((status: SyncStatus) => {
      setIsSyncing(status.state === "SYNCING");
      if (status.state === "SYNCING") {
        setSyncStatusText(isTamil ? "ஒத்திசைக்கப்படுகிறது..." : "Syncing data...");
      } else if (status.state === "OFFLINE") {
        setSyncStatusText(isTamil ? "ஆஃப்லைன் பயன்முறை" : "Offline Mode Active");
      } else if (status.state === "ERROR") {
        setSyncStatusText(
          isTamil ? "ஒத்திசைவு தோல்வியடைந்தது" : `Sync error: ${status.error || "Failed"}`
        );
      }
    });

    return () => unsubscribe();
  }, [isTamil]);

  // Handle Language Change via AuthContext (Immediate UI update + Persistence)
  const handleLanguageChange = async (newLang: "en" | "ta" | "both") => {
    setLanguage(newLang);
    if (auth?.updateLanguage) {
      await auth.updateLanguage(newLang);
    }
  };

  // Handle Preference Toggles via SettingsRepository
  const handleToggle = (
    key: "reducedMotion" | "largerText" | "highContrast",
    val: boolean,
    setter: (v: boolean) => void
  ) => {
    setter(val);
    settingsRepository.saveSetting(key, val);
  };

  // Handle Theme Change via SettingsRepository
  const handleThemeChange = (newTheme: "dark" | "light" | "system") => {
    setTheme(newTheme);
    settingsRepository.saveTheme(newTheme);
  };

  // Handle Data Sync via SyncManager.syncNow()
  const handleSyncData = async () => {
    if (!userId) {
      setSyncStatusText(isTamil ? "உள்நுழைவு தேவை" : "Authentication Required");
      return;
    }
    setIsSyncing(true);
    setSyncStatusText(null);
    try {
      await syncManager.syncNow(userId);
      setSyncStatusText(
        isTamil ? "தரவு வெற்றிகரமாக ஒத்திசைக்கப்பட்டது!" : "Data synced successfully!"
      );
    } catch (e) {
      setSyncStatusText(isTamil ? "ஒத்திசைவு தோல்வியடைந்தது." : "Sync failed.");
    } finally {
      setIsSyncing(false);
      setTimeout(() => setSyncStatusText(null), 3000);
    }
  };

  // Handle Local Cache Reset via SettingsRepository
  const handleResetCache = () => {
    if (
      window.confirm(
        isTamil ? "உள்ளூர் சேமிப்பை அழிக்கவா?" : "Reset local cache and drafts?"
      )
    ) {
      settingsRepository.clearLocalCache();
      if (typeof window !== "undefined") {
        window.location.reload();
      }
    }
  };

  // Compute User Rank & XP
  const completedIds = progressService.getCompletedScenarioIds();
  const savedSummaries = BookmarkService.getSavedSummaries();
  const totalXp = XpCalculator.calculateTotalXp(completedIds.length, savedSummaries.length);
  const rank = XpCalculator.getRankForXp(totalXp);

  return (
    <div className="min-h-screen pb-16">
      <div className="max-w-4xl mx-auto px-4 sm:px-6 pt-4 space-y-8">
        {/* Header */}
        <PageHeader
          title={isTamil ? "அமைப்புகள்" : "Settings & Preferences"}
          description={
            isTamil
              ? "உங்கள் கணக்கு, மொழி, தீம், மற்றும் அணுகல்தன்மை விருப்பங்களை அமைக்கவும்."
              : "Manage your account, language, theme preferences, and accessibility options."
          }
        />

        {/* 1. Account Section */}
        <div className="rounded-2xl border border-white/10 bg-[#121714] p-5 sm:p-6 shadow-md space-y-5">
          <div className="flex items-center gap-2 border-b border-white/5 pb-3">
            <span className="text-xl">👤</span>
            <h3 className="text-base sm:text-lg font-bold text-white">
              {isTamil ? "கணக்கு விவரங்கள்" : "Account & Profile"}
            </h3>
          </div>

          <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4">
            <div>
              <h4 className="text-base font-extrabold text-white">
                {userProfile?.name || user?.displayName || (isTamil ? "சட்டக் கற்பவர்" : "RightsQuest User")}
              </h4>
              <p className="text-xs text-gray-400">{userProfile?.email || user?.email || "guest@rightsquest.app"}</p>
              <span className="mt-2 inline-flex items-center gap-1.5 rounded-full border border-[#22C55E]/30 bg-[#22C55E]/10 px-3 py-0.5 text-xs font-bold text-[#22C55E]">
                🏆 {isTamil ? `நிலை ${rank.level}: ${rank.titleTa}` : `Level ${rank.level}: ${rank.titleEn}`} ({totalXp} XP)
              </span>
            </div>

            <div className="flex flex-wrap items-center gap-2.5 w-full sm:w-auto">
              <button
                onClick={handleSyncData}
                disabled={isSyncing}
                className="rounded-xl border border-white/10 bg-white/5 px-3.5 py-2 text-xs font-semibold text-gray-200 hover:border-[#22C55E]/40 hover:text-white transition-all disabled:opacity-50"
              >
                <span>{isSyncing ? "⏳ Syncing..." : "🔄 Sync Data"}</span>
              </button>

              <button
                onClick={handleResetCache}
                className="rounded-xl border border-amber-500/30 bg-amber-500/10 px-3.5 py-2 text-xs font-semibold text-amber-400 hover:bg-amber-500/20 transition-all"
              >
                🗑️ Reset Cache
              </button>

              {auth?.logout && (
                <button
                  onClick={() => auth.logout()}
                  className="rounded-xl border border-red-500/30 bg-red-500/10 px-3.5 py-2 text-xs font-semibold text-red-400 hover:bg-red-500/20 transition-all"
                >
                  🚪 Logout
                </button>
              )}
            </div>
          </div>

          {syncStatusText && (
            <p className="text-xs font-bold text-[#22C55E] pt-1">{syncStatusText}</p>
          )}
        </div>

        {/* 2. Language Preferences */}
        <div className="rounded-2xl border border-white/10 bg-[#121714] p-5 sm:p-6 shadow-md space-y-4">
          <div className="flex items-center gap-2 border-b border-white/5 pb-3">
            <span className="text-xl">🌐</span>
            <h3 className="text-base sm:text-lg font-bold text-white">
              {isTamil ? "மொழி விருப்பம்" : "Language Preference"}
            </h3>
          </div>

          <div className="grid grid-cols-3 gap-3 max-w-md">
            <button
              onClick={() => handleLanguageChange("en")}
              className={`rounded-xl border py-3 px-2 text-center text-xs font-bold transition-all ${
                language === "en"
                  ? "border-[#22C55E] bg-[#22C55E]/15 text-[#22C55E]"
                  : "border-white/10 bg-white/5 text-gray-300 hover:border-white/20"
              }`}
            >
              English
            </button>
            <button
              onClick={() => handleLanguageChange("ta")}
              className={`rounded-xl border py-3 px-2 text-center text-xs font-bold transition-all ${
                language === "ta"
                  ? "border-[#22C55E] bg-[#22C55E]/15 text-[#22C55E]"
                  : "border-white/10 bg-white/5 text-gray-300 hover:border-white/20"
              }`}
            >
              தமிழ் (Tamil)
            </button>
            <button
              onClick={() => handleLanguageChange("both")}
              className={`rounded-xl border py-3 px-2 text-center text-xs font-bold transition-all ${
                language === "both"
                  ? "border-[#22C55E] bg-[#22C55E]/15 text-[#22C55E]"
                  : "border-white/10 bg-white/5 text-gray-300 hover:border-white/20"
              }`}
            >
              Both (இரு மொழியும்)
            </button>
          </div>
        </div>

        {/* 3. Theme Preferences */}
        <div className="rounded-2xl border border-white/10 bg-[#121714] p-5 sm:p-6 shadow-md space-y-4">
          <div className="flex items-center gap-2 border-b border-white/5 pb-3">
            <span className="text-xl">🎨</span>
            <h3 className="text-base sm:text-lg font-bold text-white">
              {isTamil ? "தோற்றத் தலைப்பு (Theme)" : "Appearance Theme"}
            </h3>
          </div>

          <div className="grid grid-cols-3 gap-3 max-w-md">
            {(["dark", "light", "system"] as const).map((t) => (
              <button
                key={t}
                onClick={() => handleThemeChange(t)}
                className={`rounded-xl border py-3 text-center text-xs font-bold capitalize transition-all ${
                  theme === t
                    ? "border-[#22C55E] bg-[#22C55E]/15 text-[#22C55E]"
                    : "border-white/10 bg-white/5 text-gray-300 hover:border-white/20"
                }`}
              >
                {t === "dark" ? "🌙 Dark" : t === "light" ? "☀️ Light" : "💻 System"}
              </button>
            ))}
          </div>
        </div>

        {/* 4. Accessibility Section */}
        <div className="rounded-2xl border border-white/10 bg-[#121714] p-5 sm:p-6 shadow-md space-y-4">
          <div className="flex items-center gap-2 border-b border-white/5 pb-3">
            <span className="text-xl">♿</span>
            <h3 className="text-base sm:text-lg font-bold text-white">
              {isTamil ? "அணுகல்தன்மை விருப்பங்கள்" : "Accessibility Options"}
            </h3>
          </div>

          <div className="space-y-3 max-w-md">
            {/* Reduced Motion Toggle */}
            <div className="flex items-center justify-between">
              <div>
                <span className="text-xs font-bold text-white block">Reduced Motion</span>
                <span className="text-[11px] text-gray-400">Disable animations and transitions</span>
              </div>
              <input
                type="checkbox"
                checked={reducedMotion}
                onChange={(e) => handleToggle("reducedMotion", e.target.checked, setReducedMotion)}
                className="h-5 w-5 rounded border-white/20 bg-white/10 text-[#22C55E] focus:ring-0"
              />
            </div>

            {/* Larger Text Toggle */}
            <div className="flex items-center justify-between">
              <div>
                <span className="text-xs font-bold text-white block">Larger Text</span>
                <span className="text-[11px] text-gray-400">Increase reading font scale</span>
              </div>
              <input
                type="checkbox"
                checked={largerText}
                onChange={(e) => handleToggle("largerText", e.target.checked, setLargerText)}
                className="h-5 w-5 rounded border-white/20 bg-white/10 text-[#22C55E] focus:ring-0"
              />
            </div>

            {/* High Contrast Toggle */}
            <div className="flex items-center justify-between">
              <div>
                <span className="text-xs font-bold text-white block">High Contrast</span>
                <span className="text-[11px] text-gray-400">Enhance element border visibility</span>
              </div>
              <input
                type="checkbox"
                checked={highContrast}
                onChange={(e) => handleToggle("highContrast", e.target.checked, setHighContrast)}
                className="h-5 w-5 rounded border-white/20 bg-white/10 text-[#22C55E] focus:ring-0"
              />
            </div>
          </div>
        </div>

        {/* 5. About Section */}
        <div className="rounded-2xl border border-white/10 bg-[#121714] p-5 sm:p-6 shadow-md space-y-4">
          <div className="flex items-center gap-2 border-b border-white/5 pb-3">
            <span className="text-xl">ℹ️</span>
            <h3 className="text-base sm:text-lg font-bold text-white">
              {isTamil ? "செயலி பற்றி" : "About RightsQuest"}
            </h3>
          </div>

          <div className="space-y-2 text-xs text-gray-300">
            <p><strong className="text-white">Version:</strong> 1.0.0 (Production Release)</p>
            <p><strong className="text-white">Platform:</strong> Progressive Web App (PWA) Next.js App Router</p>
            <p><strong className="text-white">Developer:</strong> RightsQuest Legal Literacy Team</p>
          </div>

          <div className="flex flex-wrap gap-3 pt-2">
            <button
              onClick={() => setShowPrivacyModal(true)}
              className="text-xs text-[#22C55E] font-semibold underline hover:text-[#16A34A]"
            >
              Privacy Policy
            </button>
            <button
              onClick={() => setShowTermsModal(true)}
              className="text-xs text-[#22C55E] font-semibold underline hover:text-[#16A34A]"
            >
              Terms of Service
            </button>
          </div>
        </div>

        {/* Privacy Policy Modal */}
        {showPrivacyModal && (
          <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/70 backdrop-blur-sm p-4">
            <div className="w-full max-w-lg rounded-2xl border border-white/10 bg-[#121714] p-6 shadow-2xl space-y-4 max-h-[80vh] overflow-y-auto">
              <h3 className="text-lg font-bold text-white">Privacy Policy</h3>
              <p className="text-xs text-gray-300 leading-relaxed">
                RightsQuest respects your privacy. All learning progress and saved summaries are stored locally in your browser and synchronized securely with your authenticated Firebase account. We do not sell or share personal data with third parties.
              </p>
              <button
                onClick={() => setShowPrivacyModal(false)}
                className="rounded-xl bg-[#22C55E] px-4 py-2 text-xs font-bold text-black hover:bg-[#16A34A]"
              >
                Close
              </button>
            </div>
          </div>
        )}

        {/* Terms of Service Modal */}
        {showTermsModal && (
          <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/70 backdrop-blur-sm p-4">
            <div className="w-full max-w-lg rounded-2xl border border-white/10 bg-[#121714] p-6 shadow-2xl space-y-4 max-h-[80vh] overflow-y-auto">
              <h3 className="text-lg font-bold text-white">Terms of Service</h3>
              <p className="text-xs text-gray-300 leading-relaxed">
                RightsQuest provides educational legal literacy scenarios based on Indian statutory law (Model Tenancy Act, Code on Wages, Consumer Protection Act, POSH Act). The content is intended for informational and educational purposes only and does not constitute formal legal advice.
              </p>
              <button
                onClick={() => setShowTermsModal(false)}
                className="rounded-xl bg-[#22C55E] px-4 py-2 text-xs font-bold text-black hover:bg-[#16A34A]"
              >
                Close
              </button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
