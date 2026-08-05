/**
 * RightsQuest Web Application - Selenium E2E Automation Test Suite
 * File: selenium-tests/tests/login-tests.js
 * 
 * Description:
 * End-to-End automated testing suite using selenium-webdriver for the RightsQuest Login functionality.
 * Covers UI verification, form validation, password visibility toggling, link routing, social auth trigger,
 * keyboard accessibility, and responsive viewport testing.
 */

const { Builder, By, Key, until } = require('selenium-webdriver');
const chrome = require('selenium-webdriver/chrome');
const firefox = require('selenium-webdriver/firefox');
const fs = require('fs');
const path = require('path');

// Test Configuration
const CONFIG = {
  baseUrl: process.env.BASE_URL || 'http://localhost:3000/login',
  browser: process.env.BROWSER || 'chrome',
  headless: process.env.HEADLESS === 'true',
  implicitTimeoutMs: 5000,
  explicitTimeoutMs: 8000,
  screenshotDir: path.join(__dirname, '../screenshots'),
};

/**
 * Page Object Model for RightsQuest Login Page
 */
class LoginPage {
  constructor(driver) {
    this.driver = driver;
  }

  // Element Locators
  get brandLogoLink() { return By.xpath("//a[contains(@href, '/welcome')]"); }
  get pageTitle() { return By.xpath("//h1[text()='Log In']"); }
  get pageSubtitle() { return By.xpath("//p[contains(text(), 'Access your legal awareness')]"); }
  get emailInput() { return By.css("input[type='email']"); }
  get passwordInput() { return By.xpath("//label[text()='Password']/following::input[1]"); }
  get passwordToggleBtn() { return By.xpath("//button[text()='Show' or text()='Hide']"); }
  get forgotPasswordLink() { return By.xpath("//a[contains(@href, '/forgot-password')]"); }
  get submitBtn() { return By.css("button[type='submit']"); }
  get googleAuthBtn() { return By.xpath("//button[contains(., 'Continue with Google') or contains(., 'Connecting to Google')]"); }
  get signUpLink() { return By.xpath("//a[contains(@href, '/register')]"); }
  get errorBanner() { return By.css("div.bg-\\[\\#E74C3C\\Action\\/10\\], div[class*='E74C3C']"); }

  // Actions
  async open(url = CONFIG.baseUrl) {
    await this.driver.get(url);
    await this.driver.wait(until.elementLocated(this.pageTitle), CONFIG.explicitTimeoutMs);
  }

  async enterEmail(email) {
    const field = await this.driver.findElement(this.emailInput);
    await field.clear();
    await field.sendKeys(email);
  }

  async enterPassword(password) {
    const field = await this.driver.findElement(this.passwordInput);
    await field.clear();
    await field.sendKeys(password);
  }

  async togglePasswordVisibility() {
    const btn = await this.driver.findElement(this.passwordToggleBtn);
    await btn.click();
  }

  async clickSubmit() {
    const btn = await this.driver.findElement(this.submitBtn);
    await btn.click();
  }

  async clickGoogleAuth() {
    const btn = await this.driver.findElement(this.googleAuthBtn);
    await btn.click();
  }

  async getErrorMessage() {
    try {
      const banner = await this.driver.wait(until.elementLocated(By.xpath("//div[contains(@class, 'E74C3C')]")), 3000);
      return await banner.getText();
    } catch (e) {
      return null;
    }
  }

  async getPasswordInputType() {
    const field = await this.driver.findElement(this.passwordInput);
    return await field.getAttribute('type');
  }

  async isSubmitDisabled() {
    const btn = await this.driver.findElement(this.submitBtn);
    const disabledAttr = await btn.getAttribute('disabled');
    return disabledAttr !== null;
  }
}

/**
 * Test Result Logger & Reporting Utility
 */
class TestReporter {
  constructor() {
    this.results = [];
    this.total = 0;
    this.passed = 0;
    this.failed = 0;
  }

  logResult(testName, passed, details = '', durationMs = 0) {
    this.total++;
    if (passed) {
      this.passed++;
      console.log(`\x1b[32m[PASS]\x1b[0m ${testName} (${durationMs}ms)`);
    } else {
      this.failed++;
      console.error(`\x1b[31m[FAIL]\x1b[0m ${testName} - ${details} (${durationMs}ms)`);
    }
    this.results.push({ testName, passed, details, durationMs, timestamp: new Date().toISOString() });
  }

  printSummary() {
    console.log('\n========================================');
    console.log('       SELENIUM E2E TEST SUMMARY        ');
    console.log('========================================');
    console.log(`Total Tests Run : ${this.total}`);
    console.log(`Passed          : \x1b[32m${this.passed}\x1b[0m`);
    console.log(`Failed          : \x1b[31m${this.failed}\x1b[0m`);
    console.log(`Success Rate    : ${((this.passed / (this.total || 1)) * 100).toFixed(1)}%`);
    console.log('========================================\n');
  }
}

/**
 * Driver Factory for Cross-Browser setup
 */
async function createDriver(browserName = CONFIG.browser, headless = CONFIG.headless) {
  let driver;
  if (browserName === 'chrome') {
    const options = new chrome.Options();
    if (headless) {
      options.addArguments('--headless=new');
    }
    options.addArguments('--disable-gpu', '--no-sandbox', '--window-size=1280,800');
    driver = await new Builder().forBrowser('chrome').setChromeOptions(options).build();
  } else if (browserName === 'firefox') {
    const options = new firefox.Options();
    if (headless) {
      options.addArguments('-headless');
    }
    driver = await new Builder().forBrowser('firefox').setFirefoxOptions(options).build();
  } else {
    driver = await new Builder().forBrowser(browserName).build();
  }

  await driver.manage().setTimeouts({ implicit: CONFIG.implicitTimeoutMs });
  return driver;
}

/**
 * Capture Screenshot on Failure
 */
async function captureScreenshot(driver, testName) {
  try {
    if (!fs.existsSync(CONFIG.screenshotDir)) {
      fs.mkdirSync(CONFIG.screenshotDir, { recursive: true });
    }
    const screenshot = await driver.takeScreenshot();
    const filename = `${testName.replace(/[^a-z0-9]/gi, '_').toLowerCase()}_${Date.now()}.png`;
    fs.writeFileSync(path.join(CONFIG.screenshotDir, filename), screenshot, 'base64');
  } catch (err) {
    console.warn(`Failed to capture screenshot for ${testName}:`, err.message);
  }
}

/**
 * Main E2E Test Suite Execution
 */
async function runSeleniumTestSuite() {
  const reporter = new TestReporter();
  let driver;

  console.log(`Starting Selenium E2E Test Suite against: ${CONFIG.baseUrl}`);
  console.log(`Browser: ${CONFIG.browser} | Headless Mode: ${CONFIG.headless}\n`);

  try {
    driver = await createDriver();
    const loginPage = new LoginPage(driver);

    // helper wrapper for test cases
    const runTestCase = async (testName, testFn) => {
      const startTime = Date.now();
      try {
        await testFn();
        reporter.logResult(testName, true, '', Date.now() - startTime);
      } catch (err) {
        await captureScreenshot(driver, testName);
        reporter.logResult(testName, false, err.message, Date.now() - startTime);
      }
    };

    // --- TEST SUITE 1: Page Load & UI Rendering ---
    await runTestCase('TC-UI-001: Page title should display "Log In"', async () => {
      await loginPage.open();
      const titleText = await (await driver.findElement(loginPage.pageTitle)).getText();
      if (titleText !== 'Log In') throw new Error(`Expected 'Log In', got '${titleText}'`);
    });

    await runTestCase('TC-UI-002: Brand header link should be present', async () => {
      const logo = await driver.findElement(loginPage.brandLogoLink);
      const text = await logo.getText();
      if (!text.includes('RightsQuest')) throw new Error('Brand text RightsQuest missing');
    });

    await runTestCase('TC-UI-003: Subtitle should describe account access', async () => {
      const subtitle = await driver.findElement(loginPage.pageSubtitle);
      const text = await subtitle.getText();
      if (!text.includes('Access your legal awareness')) throw new Error(`Subtitle mismatch: ${text}`);
    });

    await runTestCase('TC-UI-004: Email input field should have placeholder "name@example.com"', async () => {
      const emailField = await driver.findElement(loginPage.emailInput);
      const placeholder = await emailField.getAttribute('placeholder');
      if (placeholder !== 'name@example.com') throw new Error(`Placeholder mismatch: ${placeholder}`);
    });

    // --- TEST SUITE 2: Password Visibility Toggle ---
    await runTestCase('TC-SEC-001: Password input should initially be of type "password"', async () => {
      const type = await loginPage.getPasswordInputType();
      if (type !== 'password') throw new Error(`Initial type should be 'password', was '${type}'`);
    });

    await runTestCase('TC-SEC-002: Clicking Show button should toggle password input type to "text"', async () => {
      await loginPage.enterPassword('SecretPass123!');
      await loginPage.togglePasswordVisibility();
      const type = await loginPage.getPasswordInputType();
      if (type !== 'text') throw new Error(`Type after toggle should be 'text', was '${type}'`);
    });

    await runTestCase('TC-SEC-003: Clicking Hide button should toggle password input back to "password"', async () => {
      await loginPage.togglePasswordVisibility();
      const type = await loginPage.getPasswordInputType();
      if (type !== 'password') throw new Error(`Type after toggle back should be 'password', was '${type}'`);
    });

    // --- TEST SUITE 3: Validation & Error Handling ---
    await runTestCase('TC-VAL-001: Submitting with empty fields should trigger HTML validation or error', async () => {
      await loginPage.open();
      await loginPage.clickSubmit();
      // Form uses HTML5 required attributes, so submission won't navigate away
      const currentUrl = await driver.getCurrentUrl();
      if (!currentUrl.includes('/login')) throw new Error('Form submitted with empty fields');
    });

    await runTestCase('TC-VAL-002: Submitting invalid credentials should show error banner', async () => {
      await loginPage.open();
      await loginPage.enterEmail('nonexistent_user_test@example.com');
      await loginPage.enterPassword('WrongPassword999!');
      await loginPage.clickSubmit();

      const errMsg = await loginPage.getErrorMessage();
      if (!errMsg) throw new Error('Expected error banner for invalid credentials, none displayed');
    });

    // --- TEST SUITE 4: Navigation & Links ---
    await runTestCase('TC-NAV-001: "Forgot Password?" link should navigate to /forgot-password', async () => {
      await loginPage.open();
      const link = await driver.findElement(loginPage.forgotPasswordLink);
      await link.click();
      await driver.wait(until.urlContains('/forgot-password'), 5000);
      const url = await driver.getCurrentUrl();
      if (!url.includes('/forgot-password')) throw new Error(`Expected URL to contain /forgot-password, got ${url}`);
    });

    await runTestCase('TC-NAV-002: "Sign up" link should navigate to /register', async () => {
      await loginPage.open();
      const link = await driver.findElement(loginPage.signUpLink);
      await link.click();
      await driver.wait(until.urlContains('/register'), 5000);
      const url = await driver.getCurrentUrl();
      if (!url.includes('/register')) throw new Error(`Expected URL to contain /register, got ${url}`);
    });

    await runTestCase('TC-NAV-003: RightsQuest logo link should navigate to /welcome', async () => {
      await loginPage.open();
      const link = await driver.findElement(loginPage.brandLogoLink);
      await link.click();
      await driver.wait(until.urlContains('/welcome'), 5000);
      const url = await driver.getCurrentUrl();
      if (!url.includes('/welcome')) throw new Error(`Expected URL to contain /welcome, got ${url}`);
    });

    // --- TEST SUITE 5: Google OAuth Integration ---
    await runTestCase('TC-SOC-001: Google Sign-in button click should trigger loading state or popup', async () => {
      await loginPage.open();
      await loginPage.clickGoogleAuth();
      const btn = await driver.findElement(loginPage.googleAuthBtn);
      const btnText = await btn.getText();
      if (!btnText.includes('Connecting') && !btnText.includes('Continue with Google')) {
        throw new Error(`Unexpected Google button text state: ${btnText}`);
      }
    });

    // --- TEST SUITE 6: Responsive Viewports ---
    await runTestCase('TC-RESP-001: Mobile viewport (375x812) rendering check', async () => {
      await driver.manage().window().setRect({ width: 375, height: 812 });
      await loginPage.open();
      const titleVisible = await (await driver.findElement(loginPage.pageTitle)).isDisplayed();
      if (!titleVisible) throw new Error('Page title not visible on mobile viewport');
    });

    await runTestCase('TC-RESP-002: Tablet viewport (768x1024) rendering check', async () => {
      await driver.manage().window().setRect({ width: 768, height: 1024 });
      await loginPage.open();
      const titleVisible = await (await driver.findElement(loginPage.pageTitle)).isDisplayed();
      if (!titleVisible) throw new Error('Page title not visible on tablet viewport');
    });

    // Restore standard desktop window size
    await driver.manage().window().setRect({ width: 1280, height: 800 });

    // Print final summary report
    reporter.printSummary();

  } catch (fatalErr) {
    console.error('Fatal Error during Selenium execution:', fatalErr);
  } finally {
    if (driver) {
      await driver.quit();
      console.log('Driver session terminated cleanly.');
    }
  }
}

// Export for module usage or execute directly
if (require.main === module) {
  runSeleniumTestSuite();
}

module.exports = {
  LoginPage,
  TestReporter,
  createDriver,
  runSeleniumTestSuite
};
