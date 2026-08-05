# RightsQuest Mobile API Baseline & Load Testing Framework

This directory (`load-testing`) contains a Node.js and Python performance engineering framework designed to execute baseline load tests against the RightsQuest application API and generate styled executive Excel reports.

## Workload Configuration
- **Virtual Users (VUs)**: 100 concurrent VUs
- **Duration**: 60 seconds (1 minute)
- **Target Workload**: Thousands of HTTP requests across 9 core mobile endpoints (Auth, User Profile, Completed Scenarios, Saved Summaries, Achievements, Learning Modules, Daily Challenge, Health Check).

## Collected Metrics
1. **Traffic Metrics**: Total Requests, Successful Requests, Failed Requests, Requests Per Second (RPS), Error Rate (%).
2. **Response Time Metrics**: Avg Response Time, Min Response Time, Max Response Time, P50, P90, P95, P99.
3. **HTTP Status Breakdown**: HTTP 200, 400, 401, 403, 404, 429, 500.
4. **Reliability & Network**: Duration, Concurrent VUs, Throughput (KB/s), Timeout Count, Network Errors.

## Execution Guide

1. **Run the Baseline Load Test**:
   ```bash
   cd load-testing
   node load-test-baseline.js
   ```
   This will simulate 100 Virtual Users continuously making requests for 60 seconds and save raw metrics to `load_test_results.json`.

2. **Generate the Excel Report**:
   ```bash
   python generate-load-report.py
   ```
   This generates `load_test_report.xlsx` containing:
   - **Sheet 1 - Executive Summary**: Core KPI Cards, Executive Summary Table & Benchmark status.
   - **Sheet 2 - Performance Metrics**: Tabular breakdown of traffic, latencies, HTTP codes, and errors.
   - **Sheet 3 - Endpoint Results**: Per-endpoint breakdown (RPS, Avg/Min/Max Latencies, Errors, Status).
   - **Sheet 4 - Recommendations**: Automated production readiness report and optimization suggestions.

3. **Run Full Test & Report Workflow**:
   ```bash
   npm run test:full
   ```
