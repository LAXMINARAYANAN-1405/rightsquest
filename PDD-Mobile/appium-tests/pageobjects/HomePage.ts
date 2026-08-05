import BasePage from './BasePage';

export class HomePage extends BasePage {
    // Top Bar & Header
    public get userGreeting() { return $('~text_user_greeting'); }
    public get streakCounter() { return $('~text_streak_counter'); }
    public get totalXpText() { return $('~text_total_xp'); }
    public get notificationBell() { return $('~btn_notifications'); }

    // Bottom Navigation Elements
    public get navHome() { return $('~nav_item_home'); }
    public get navLearn() { return $('~nav_item_learn'); }
    public get navLibrary() { return $('~nav_item_library'); }
    public get navProgress() { return $('~nav_item_progress'); }
    public get navSettings() { return $('~nav_item_settings'); }

    // Dashboard Cards
    public get dailyChallengeCard() { return $('~card_daily_challenge'); }
    public get startDailyChallengeButton() { return $('~btn_start_daily_challenge'); }
    public get continueLearningSection() { return $('~section_continue_learning'); }
    public get quickActionScenarios() { return $('~btn_quick_scenarios'); }

    // Actions
    public async navigateToTab(tab: 'home' | 'learn' | 'library' | 'progress' | 'settings') {
        switch (tab) {
            case 'home': await this.navHome.click(); break;
            case 'learn': await this.navLearn.click(); break;
            case 'library': await this.navLibrary.click(); break;
            case 'progress': await this.navProgress.click(); break;
            case 'settings': await this.navSettings.click(); break;
        }
    }

    public async launchDailyChallenge() {
        await this.startDailyChallengeButton.click();
    }
}

export default new HomePage();
