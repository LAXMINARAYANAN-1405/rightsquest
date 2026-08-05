import { expect } from 'chai';
import HomePage from '../pageobjects/HomePage';

describe('RightsQuest E2E - Home Dashboard & Navigation Suite', () => {

    it('TC-HOM-001: Should display User Greeting, Streak Counter, and Total XP on Home Dashboard', async () => {
        await HomePage.navigateToTab('home');
        expect(await HomePage.userGreeting.isDisplayed()).to.be.true;
        expect(await HomePage.streakCounter.isDisplayed()).to.be.true;
        expect(await HomePage.totalXpText.isDisplayed()).to.be.true;
    });

    it('TC-HOM-002: Should navigate smoothly across bottom navigation tabs (Home -> Learn -> Library -> Progress -> Settings)', async () => {
        await HomePage.navigateToTab('learn');
        await HomePage.navigateToTab('library');
        await HomePage.navigateToTab('progress');
        await HomePage.navigateToTab('settings');
        await HomePage.navigateToTab('home');
    });

    it('TC-HOM-003: Should launch Daily Challenge from Home Dashboard card', async () => {
        expect(await HomePage.dailyChallengeCard.isDisplayed()).to.be.true;
        await HomePage.launchDailyChallenge();
    });
});
