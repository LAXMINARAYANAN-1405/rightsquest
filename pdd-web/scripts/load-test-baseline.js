/**
 * RightsQuest Web (pdd-web) - Baseline / Load Testing Suite
 * Configuration: 100 Virtual Users (VUs) running continuously for 60 seconds.
 * Measures: Requests Per Second (RPS), Response Times (Min, Avg, Max, P50, P90, P95, P99),
 * and HTTP status code distributions.
 */

const http = require('http');
const https = require('https');
const { URL } = require('url');

const TARGET_URL = process.env.TEST_URL || 'http://localhost:3000';
const VIRTUAL_USERS = parseInt(process.env.VUS || '100', 10);
const DURATION_SECONDS = parseInt(process.env.DURATION || '60', 10);

const ENDPOINTS = [
  '/',
  '/home',
  '/learn',
  '/progress'
];

let totalRequests = 0;
let totalErrors = 0;
let statusCodes = {};
const responseTimes = [];

let isRunning = true;
const startTime = Date.now();

// Configure HTTP Agent with keep-alive for concurrent connections
const parsedUrl = new URL(TARGET_URL);
const isHttps = parsedUrl.protocol === 'https:';
const httpModule = isHttps ? https : http;

const agent = new httpModule.Agent({
  keepAlive: true,
  maxSockets: VIRTUAL_USERS * 2,
  timeout: 10000,
});

function makeRequest(vuId) {
  if (!isRunning) return;

  const endpoint = ENDPOINTS[totalRequests % ENDPOINTS.length];
  const reqUrl = new URL(endpoint, TARGET_URL);

  const reqStart = process.hrtime.bigint();

  const req = httpModule.get(reqUrl, { agent, headers: { 'User-Agent': `RightsQuest-VU/${vuId}` } }, (res) => {
    let body = '';
    res.on('data', (chunk) => { body += chunk; });
    res.on('end', () => {
      const reqEnd = process.hrtime.bigint();
      const latencyMs = Number(reqEnd - reqStart) / 1e6;

      totalRequests++;
      statusCodes[res.statusCode] = (statusCodes[res.statusCode] || 0) + 1;
      responseTimes.push(latencyMs);

      if (isRunning) {
        setImmediate(() => makeRequest(vuId));
      }
    });
  });

  req.on('error', (err) => {
    const reqEnd = process.hrtime.bigint();
    const latencyMs = Number(reqEnd - reqStart) / 1e6;

    totalRequests++;
    totalErrors++;
    statusCodes['ERR'] = (statusCodes['ERR'] || 0) + 1;
    responseTimes.push(latencyMs);

    if (isRunning) {
      setTimeout(() => makeRequest(vuId), 50); // slight backoff on network failure
    }
  });

  req.setTimeout(10000, () => {
    req.destroy(new Error('Request timeout'));
  });
}

function computePercentile(sortedArr, percentile) {
  if (sortedArr.length === 0) return 0;
  const index = Math.ceil((percentile / 100) * sortedArr.length) - 1;
  return sortedArr[Math.max(0, Math.min(index, sortedArr.length - 1))];
}

function printLiveStats() {
  const elapsedSec = (Date.now() - startTime) / 1000;
  const currentRPS = Math.round(totalRequests / elapsedSec);
  process.stdout.write(`\r⏱  Running Baseline Load Test... Elapsed: ${elapsedSec.toFixed(1)}s / ${DURATION_SECONDS}s | Requests: ${totalRequests} | Current RPS: ${currentRPS} req/sec`);
}

console.log(`=======================================================`);
console.log(`🚀 STARTING BASELINE / LOAD TEST`);
console.log(`=======================================================`);
console.log(`• Target Server   : ${TARGET_URL}`);
console.log(`• Virtual Users   : ${VIRTUAL_USERS}`);
console.log(`• Duration        : ${DURATION_SECONDS} seconds`);
console.log(`• Endpoints Tested: ${ENDPOINTS.join(', ')}`);
console.log(`=======================================================\n`);

// Start worker loops for each Virtual User
for (let i = 1; i <= VIRTUAL_USERS; i++) {
  makeRequest(i);
}

const interval = setInterval(printLiveStats, 500);

setTimeout(() => {
  isRunning = false;
  clearInterval(interval);

  const endTime = Date.now();
  const durationSec = (endTime - startTime) / 1000;
  const rps = (totalRequests / durationSec).toFixed(2);

  // Compute Latency Stats
  responseTimes.sort((a, b) => a - b);
  const minLatency = responseTimes.length ? responseTimes[0].toFixed(2) : '0';
  const maxLatency = responseTimes.length ? responseTimes[responseTimes.length - 1].toFixed(2) : '0';
  const avgLatency = responseTimes.length ? (responseTimes.reduce((a, b) => a + b, 0) / responseTimes.length).toFixed(2) : '0';
  const p50 = computePercentile(responseTimes, 50).toFixed(2);
  const p90 = computePercentile(responseTimes, 90).toFixed(2);
  const p95 = computePercentile(responseTimes, 95).toFixed(2);
  const p99 = computePercentile(responseTimes, 99).toFixed(2);

  console.log(`\n\n=======================================================`);
  console.log(`📊 LOAD TEST RESULTS SUMMARY`);
  console.log(`=======================================================`);
  console.log(`⏱ Total Duration       : ${durationSec.toFixed(2)} seconds`);
  console.log(`📦 Total Requests Sent  : ${totalRequests}`);
  console.log(`⚡ Requests Per Second  : ${rps} req/sec`);
  console.log(`❌ Failed Requests      : ${totalErrors}`);
  console.log(`-------------------------------------------------------`);
  console.log(`⏱ Response Time (Latency):`);
  console.log(`   • Minimum           : ${minLatency} ms`);
  console.log(`   • Average           : ${avgLatency} ms`);
  console.log(`   • Maximum           : ${maxLatency} ms (${(maxLatency/1000).toFixed(2)} s)`);
  console.log(`   • P50 (Median)      : ${p50} ms`);
  console.log(`   • P90               : ${p90} ms`);
  console.log(`   • P95               : ${p95} ms`);
  console.log(`   • P99               : ${p99} ms`);
  console.log(`-------------------------------------------------------`);
  console.log(`🔢 HTTP Status Breakdown:`);
  for (const [code, count] of Object.entries(statusCodes)) {
    console.log(`   • Code ${code}           : ${count} requests`);
  }
  console.log(`=======================================================\n`);

  process.exit(totalErrors > (totalRequests * 0.05) ? 1 : 0);
}, DURATION_SECONDS * 1000);
