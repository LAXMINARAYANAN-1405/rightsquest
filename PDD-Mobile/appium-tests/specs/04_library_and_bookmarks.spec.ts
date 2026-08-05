import { expect } from 'chai';
import HomePage from '../pageobjects/HomePage';
import { libraryPage } from '../pageobjects/LibraryPage';

describe('RightsQuest E2E - Library & Bookmarks Suite', () => {

    it('TC-LIB-001: Should search legal library for consumer protection acts', async () => {
        await HomePage.navigateToTab('library');
        await libraryPage.searchLibrary('Consumer');
        expect(await libraryPage.articleCardFirst.isDisplayed()).to.be.true;
    });

    it('TC-LIB-002: Should toggle bookmark icon on article card', async () => {
        await libraryPage.toggleBookmarkOnCurrentArticle();
        await libraryPage.tabBookmarks.click();
        expect(await libraryPage.articleCardFirst.isDisplayed()).to.be.true;
    });
});
