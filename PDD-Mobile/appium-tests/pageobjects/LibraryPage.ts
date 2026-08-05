import BasePage from './BasePage';

export class LibraryPage extends BasePage {
    public get searchLibraryInput() { return $('~input_search_library'); }
    public get tabArticles() { return $('~tab_articles'); }
    public get tabBookmarks() { return $('~tab_bookmarks'); }
    public get tabOffline() { return $('~tab_offline'); }
    public get articleCardFirst() { return $('~card_article_0'); }
    public get bookmarkIconButton() { return $('~btn_bookmark_article'); }
    public get downloadOfflineButton() { return $('~btn_download_offline'); }

    public async searchLibrary(keyword: string) {
        await this.searchLibraryInput.setValue(keyword);
        await this.hideKeyboardIfShown();
    }

    public async toggleBookmarkOnCurrentArticle() {
        await this.bookmarkIconButton.click();
    }
}

export class ProgressPage extends BasePage {
    public get streakDaysText() { return $('~text_streak_days'); }
    public get totalXpSummary() { return $('~text_total_xp_summary'); }
    public get badgesGrid() { return $('~grid_badges'); }
    public get firstBadge() { return $('~badge_item_0'); }
    public get accuracyChart() { return $('~chart_quiz_accuracy'); }
    public get downloadCertificateButton() { return $('~btn_download_certificate'); }
}

export class SettingsPage extends BasePage {
    public get themeToggleSwitch() { return $('~switch_dark_theme'); }
    public get languageDropdown() { return $('~dropdown_language'); }
    public get notificationSwitch() { return $('~switch_notifications'); }
    public get syncNowButton() { return $('~btn_sync_now'); }
    public get syncStatusText() { return $('~text_sync_status'); }
    public get clearCacheButton() { return $('~btn_clear_cache'); }
    public get logoutButton() { return $('~btn_logout'); }

    public async toggleDarkTheme() {
        await this.themeToggleSwitch.click();
    }

    public async triggerDataSync() {
        await this.syncNowButton.click();
    }

    public async logout() {
        await this.logoutButton.click();
    }
}

export const libraryPage = new LibraryPage();
export const progressPage = new ProgressPage();
export const settingsPage = new SettingsPage();
