import { expect } from 'chai';
import OnboardingPage from '../pageobjects/OnboardingPage';
import AuthPage from '../pageobjects/AuthPage';

describe('RightsQuest E2E - Onboarding & Authentication Suite', () => {

    beforeEach(async () => {
        // Prepare app state or restart app session if needed
    });

    it('TC-ONB-001: Should launch app and display splash logo correctly', async () => {
        const isSplashVisible = await OnboardingPage.waitForElementDisplayed(OnboardingPage.splashLogo, 5000);
        expect(isSplashVisible).to.be.true;
    });

    it('TC-ONB-002: Should navigate to Language Selection screen after Splash', async () => {
        const isLanguageTitleVisible = await OnboardingPage.waitForElementDisplayed(OnboardingPage.languageTitle, 10000);
        expect(isLanguageTitleVisible).to.be.true;
    });

    it('TC-ONB-003: Should allow user to select English language and proceed to Goals screen', async () => {
        await OnboardingPage.selectLanguage('English');
        const isGoalsTitleVisible = await OnboardingPage.waitForElementDisplayed(OnboardingPage.goalsTitle, 5000);
        expect(isGoalsTitleVisible).to.be.true;
    });

    it('TC-ONB-004: Should allow selecting learning goals and navigating to Welcome screen', async () => {
        await OnboardingPage.selectGoals(['Workers Rights', 'Consumer Rights']);
        const isWelcomeVisible = await OnboardingPage.waitForElementDisplayed(OnboardingPage.welcomeTitle, 5000);
        expect(isWelcomeVisible).to.be.true;
    });

    it('TC-ONB-005: Should complete Welcome screen and reach Sign In view', async () => {
        await OnboardingPage.completeWelcomeScreen();
        const isLoginTitleVisible = await AuthPage.waitForElementDisplayed(AuthPage.loginTitle, 5000);
        expect(isLoginTitleVisible).to.be.true;
    });

    it('TC-ATH-001: Should display error validation on invalid email login attempt', async () => {
        await AuthPage.login('invalid-email-format', 'Password123!');
        const isErrorDisplayed = await AuthPage.waitForElementDisplayed(AuthPage.errorMessageText, 3000);
        expect(isErrorDisplayed).to.be.true;
    });

    it('TC-ATH-002: Should navigate to Registration screen from Sign In link', async () => {
        await AuthPage.registerLink.click();
        const isRegisterVisible = await AuthPage.waitForElementDisplayed(AuthPage.registerTitle, 3000);
        expect(isRegisterVisible).to.be.true;
    });

    it('TC-ATH-003: Should successfully register a new user account with valid credentials', async () => {
        const testEmail = `testuser_${Date.now()}@example.com`;
        await AuthPage.register('Automation Tester', testEmail, 'Test@12345');
        // Verify automatic redirect or success assertion
    });
});
