import BasePage from './BasePage';

export class OnboardingPage extends BasePage {
    // Selectors
    public get splashLogo() { return $('~splash_logo'); }
    public get languageTitle() { return $('//*[@text="Choose Your Preferred Language"]'); }
    public get englishOption() { return $('~lang_english'); }
    public get hindiOption() { return $('~lang_hindi'); }
    public get teluguOption() { return $('~lang_telugu'); }
    public get continueButton() { return $('~btn_continue'); }
    public get goalsTitle() { return $('//*[@text="What are your learning goals?"]'); }
    public get goalWorkersRights() { return $('~goal_workers_rights'); }
    public get goalConsumerRights() { return $('~goal_consumer_rights'); }
    public get goalTenantRights() { return $('~goal_tenant_rights'); }
    public get finishOnboardingButton() { return $('~btn_finish_onboarding'); }
    public get welcomeTitle() { return $('//*[@text="Welcome to RightsQuest"]'); }
    public get getStartedButton() { return $('~btn_get_started'); }

    // Actions
    public async selectLanguage(language: 'English' | 'Hindi' | 'Telugu') {
        if (language === 'English') await this.englishOption.click();
        else if (language === 'Hindi') await this.hindiOption.click();
        else if (language === 'Telugu') await this.teluguOption.click();
        await this.continueButton.click();
    }

    public async selectGoals(goals: string[]) {
        for (const goal of goals) {
            if (goal.includes('Worker')) await this.goalWorkersRights.click();
            if (goal.includes('Consumer')) await this.goalConsumerRights.click();
            if (goal.includes('Tenant')) await this.goalTenantRights.click();
        }
        await this.finishOnboardingButton.click();
    }

    public async completeWelcomeScreen() {
        await this.getStartedButton.click();
    }
}

export default new OnboardingPage();
