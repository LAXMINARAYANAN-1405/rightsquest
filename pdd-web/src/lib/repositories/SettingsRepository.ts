export interface AppSettings {
  theme: "dark" | "light" | "system";
  reducedMotion: boolean;
  largerText: boolean;
  highContrast: boolean;
  dailyReminder: boolean;
  weeklyReminder: boolean;
}

const LOCAL_STORAGE_KEYS = {
  theme: "rq_theme",
  reducedMotion: "rq_reduced_motion",
  largerText: "rq_larger_text",
  highContrast: "rq_high_contrast",
  dailyReminder: "rq_daily_reminder",
  weeklyReminder: "rq_weekly_reminder",
};

/**
 * SettingsRepository
 * Single persistence layer for application UI & preference settings in localStorage.
 * 
 * Compliant with Repository Coding Standard Version 1.0.
 */
export class SettingsRepository {
  private static instance: SettingsRepository;

  private constructor() {}

  public static getInstance(): SettingsRepository {
    if (!SettingsRepository.instance) {
      SettingsRepository.instance = new SettingsRepository();
    }
    return SettingsRepository.instance;
  }

  /**
   * Reads all application settings from local storage
   */
  getSettings(): AppSettings {
    const defaults: AppSettings = {
      theme: "dark",
      reducedMotion: false,
      largerText: false,
      highContrast: false,
      dailyReminder: true,
      weeklyReminder: true,
    };

    if (typeof window === "undefined") return defaults;

    try {
      const storedTheme = localStorage.getItem(LOCAL_STORAGE_KEYS.theme) as AppSettings["theme"];
      const storedMotion = localStorage.getItem(LOCAL_STORAGE_KEYS.reducedMotion);
      const storedText = localStorage.getItem(LOCAL_STORAGE_KEYS.largerText);
      const storedContrast = localStorage.getItem(LOCAL_STORAGE_KEYS.highContrast);
      const storedDaily = localStorage.getItem(LOCAL_STORAGE_KEYS.dailyReminder);
      const storedWeekly = localStorage.getItem(LOCAL_STORAGE_KEYS.weeklyReminder);

      return {
        theme: storedTheme || defaults.theme,
        reducedMotion: storedMotion !== null ? storedMotion === "true" : defaults.reducedMotion,
        largerText: storedText !== null ? storedText === "true" : defaults.largerText,
        highContrast: storedContrast !== null ? storedContrast === "true" : defaults.highContrast,
        dailyReminder: storedDaily !== null ? storedDaily === "true" : defaults.dailyReminder,
        weeklyReminder: storedWeekly !== null ? storedWeekly === "true" : defaults.weeklyReminder,
      };
    } catch (e) {
      console.error("[SettingsRepository] Failed to read app settings from localStorage", e);
      return defaults;
    }
  }

  /**
   * Save theme setting to local storage and apply to DOM
   */
  saveTheme(theme: "dark" | "light" | "system"): void {
    if (typeof window === "undefined") return;
    try {
      localStorage.setItem(LOCAL_STORAGE_KEYS.theme, theme);
      this.applySettingsToDOM();
    } catch (e) {
      console.error("[SettingsRepository] Failed to save theme setting", e);
    }
  }

  /**
   * Save a single boolean setting key to local storage and apply to DOM
   */
  saveSetting(key: keyof Omit<AppSettings, "theme">, val: boolean): void {
    if (typeof window === "undefined") return;
    const storageKey = LOCAL_STORAGE_KEYS[key];
    if (!storageKey) return;
    try {
      localStorage.setItem(storageKey, String(val));
      this.applySettingsToDOM();
    } catch (e) {
      console.error(`[SettingsRepository] Failed to save setting ${key}`, e);
    }
  }

  /**
   * Save complete application settings object to local storage
   */
  saveSettings(settings: AppSettings): void {
    this.saveTheme(settings.theme);
    this.saveSetting("reducedMotion", settings.reducedMotion);
    this.saveSetting("largerText", settings.largerText);
    this.saveSetting("highContrast", settings.highContrast);
    this.saveSetting("dailyReminder", settings.dailyReminder);
    this.saveSetting("weeklyReminder", settings.weeklyReminder);
    this.applySettingsToDOM();
  }

  /**
   * Applies current application theme and accessibility attributes to document DOM
   */
  applySettingsToDOM(): void {
    if (typeof window === "undefined" || typeof document === "undefined") return;

    const settings = this.getSettings();
    const root = document.documentElement;

    // 1. Theme application
    let effectiveTheme = settings.theme;
    if (effectiveTheme === "system") {
      const isSystemDark = window.matchMedia("(prefers-color-scheme: dark)").matches;
      effectiveTheme = isSystemDark ? "dark" : "light";
    }

    if (effectiveTheme === "light") {
      root.classList.remove("dark");
      root.classList.add("light");
    } else {
      root.classList.remove("light");
      root.classList.add("dark");
    }

    // 2. Accessibility attributes application
    if (settings.reducedMotion) {
      root.setAttribute("data-reduced-motion", "true");
    } else {
      root.removeAttribute("data-reduced-motion");
    }

    if (settings.largerText) {
      root.setAttribute("data-larger-text", "true");
    } else {
      root.removeAttribute("data-larger-text");
    }

    if (settings.highContrast) {
      root.setAttribute("data-high-contrast", "true");
    } else {
      root.removeAttribute("data-high-contrast");
    }
  }

  /**
   * Clear local storage cache (for reset cache action)
   */
  clearLocalCache(): void {
    if (typeof window === "undefined") return;
    try {
      localStorage.clear();
      this.applySettingsToDOM();
    } catch (e) {
      console.error("[SettingsRepository] Failed to clear local storage cache", e);
    }
  }
}

export const settingsRepository = SettingsRepository.getInstance();
