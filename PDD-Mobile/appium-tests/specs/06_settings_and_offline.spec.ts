import { expect } from 'chai';
import HomePage from '../pageobjects/HomePage';
import { settingsPage } from '../pageobjects/LibraryPage';

describe('RightsQuest E2E - Settings & Offline Sync Suite', () => {

    it('TC-SET-001: Should toggle dark theme mode from settings', async () => {
        await HomePage.navigateToTab('settings');
        await settingsPage.toggleDarkTheme();
    });

    it('TC-SET-002: Should trigger manual Firestore offline queue synchronization', async () => {
        await settingsPage.triggerDataSync();
        expect(await settingsPage.syncStatusText.getText()).to.include('Synced');
    });

    it('TC-SET-003: Should log out user session and redirect to Welcome view', async () => {
        await settingsPage.logout();
    });
});
