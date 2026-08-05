import { expect } from 'chai';
import HomePage from '../pageobjects/HomePage';
import LearnPage from '../pageobjects/LearnPage';
import ScenarioPlayerPage from '../pageobjects/ScenarioPlayerPage';

describe('RightsQuest E2E - Learn Modules & Scenario Player Suite', () => {

    it('TC-LRN-001: Should filter modules by Labor Rights category', async () => {
        await HomePage.navigateToTab('learn');
        await LearnPage.selectFilter('labor');
        expect(await LearnPage.moduleCardFirst.isDisplayed()).to.be.true;
    });

    it('TC-LRN-002: Should search for specific legal module via search input', async () => {
        await LearnPage.searchModule('Minimum Wage');
        expect(await LearnPage.moduleTitleText.getText()).to.include('Wage');
    });

    it('TC-SCN-001: Should launch interactive scenario player and submit option A', async () => {
        await LearnPage.openFirstModule();
        expect(await ScenarioPlayerPage.scenarioQuestionText.isDisplayed()).to.be.true;
        await ScenarioPlayerPage.selectOptionAndSubmit('A');
        expect(await ScenarioPlayerPage.feedbackBanner.isDisplayed()).to.be.true;
        expect(await ScenarioPlayerPage.explanationText.isDisplayed()).to.be.true;
    });

    it('TC-SCN-002: Should award XP and advance to next scenario on user action', async () => {
        expect(await ScenarioPlayerPage.xpGainedBadge.isDisplayed()).to.be.true;
        await ScenarioPlayerPage.proceedToNextScenario();
    });
});
