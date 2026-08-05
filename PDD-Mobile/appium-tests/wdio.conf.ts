import type { Options } from '@wdio/types';

export const config: Options.Testrunner = {
    runner: 'local',
    autoCompileOpts: {
        autoCompile: true,
        tsNodeOpts: {
            transpileOnly: true,
            project: './tsconfig.json'
        }
    },
    specs: [
        './specs/**/*.spec.ts'
    ],
    exclude: [],
    maxInstances: 1,
    capabilities: [{
        platformName: 'Android',
        'appium:deviceName': 'Android Emulator',
        'appium:platformVersion': '14.0',
        'appium:automationName': 'UiAutomator2',
        'appium:app': '../app/build/outputs/apk/debug/app-debug.apk',
        'appium:appPackage': 'com.rightsquest.app',
        'appium:appActivity': 'com.rightsquest.app.MainActivity',
        'appium:noReset': false,
        'appium:fullReset': false,
        'appium:newCommandTimeout': 300,
        'appium:autoGrantPermissions': true
    }],
    logLevel: 'info',
    bail: 0,
    baseUrl: 'http://localhost',
    waitforTimeout: 10000,
    connectionRetryTimeout: 120000,
    connectionRetryCount: 3,
    services: ['appium'],
    framework: 'mocha',
    reporters: ['spec'],
    mochaOpts: {
        ui: 'bdd',
        timeout: 60000
    },
    beforeSession: function () {
        console.log('--- Starting RightsQuest E2E Appium Test Suite ---');
    },
    afterTest: async function (test, context, { error, duration, passed, retries }) {
        if (!passed) {
            console.log(`[FAILED] ${test.title}`);
            await driver.takeScreenshot();
        }
    }
};
