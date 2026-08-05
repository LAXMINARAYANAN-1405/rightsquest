"use client";

import React, { useEffect } from "react";
import { settingsRepository } from "@/lib/repositories/SettingsRepository";

interface ThemeProviderProps {
  children: React.ReactNode;
}

export const ThemeProvider: React.FC<ThemeProviderProps> = ({ children }) => {
  useEffect(() => {
    // 1. Initial DOM settings application on client mount
    settingsRepository.applySettingsToDOM();

    // 2. Attach listener for OS system theme changes
    const mediaQuery = window.matchMedia("(prefers-color-scheme: dark)");
    const handleSystemThemeChange = () => {
      const currentSettings = settingsRepository.getSettings();
      if (currentSettings.theme === "system") {
        settingsRepository.applySettingsToDOM();
      }
    };

    if (mediaQuery.addEventListener) {
      mediaQuery.addEventListener("change", handleSystemThemeChange);
    } else {
      mediaQuery.addListener(handleSystemThemeChange);
    }

    return () => {
      if (mediaQuery.removeEventListener) {
        mediaQuery.removeEventListener("change", handleSystemThemeChange);
      } else {
        mediaQuery.removeListener(handleSystemThemeChange);
      }
    };
  }, []);

  return <>{children}</>;
};
