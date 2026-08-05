# RightsQuest Appium E2E Automation Framework

This directory (`appium-tests`) contains the E2E Appium test suite and test case generator for the RightsQuest Mobile Frontend Application.

## Setup Instructions

1. **Install Dependencies**:
   ```bash
   cd appium-tests
   npm install
   ```

2. **Prerequisites**:
   - Node.js (v18+)
   - Appium 2.x server (`npm install -g appium`)
   - UiAutomator2 driver (`appium driver install uiautomator2`)
   - Android SDK / Emulator running API level 30+

3. **Run E2E Tests**:
   - All suites:
     ```bash
     npm test
     ```
   - Specific suite:
     ```bash
     npm run test:onboarding
     npm run test:home
     npm run test:learn
     npm run test:library
     npm run test:progress
     npm run test:settings
     ```

4. **Generate Excel Test Report (300+ Test Cases)**:
   ```bash
   python generate_excel_reports.py
   ```
   This will generate `appium_test_cases_report.xlsx` containing:
   - Executive Summary Dashboard sheet (Metrics, charts, tables, completion status)
   - Test Details sheet with >300 granular test cases across 10 functional modules.
