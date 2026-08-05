import { expect } from 'chai';
import HomePage from '../pageobjects/HomePage';
import { progressPage } from '../pageobjects/LibraryPage';

describe('RightsQuest E2E - Progress & Achievements Suite', () => {

    it('TC-PRG-001: Should display learning statistics, total XP, and streak days', async () => {
        await HomePage.navigateToTab('progress');
        expect(await progressPage.streakDaysText.isDisplayed()).to.be.true;
        expect(await progressPage.totalXpSummary.isDisplayed()).to.be.true;
    });

    it('TC-PRG-002: Should render unlocked and locked badges grid', async () => {
        expect(await progressPage.badgesGrid.isDisplayed()).to.be.true;
        expect(await progressPage.firstBadge.isDisplayed()).to.be.true;
    });
});
