import http from 'k6/http';
import { check } from 'k6';
import { Counter, Trend } from 'k6/metrics';

// ============================================================
// Ticket Detail Read Benchmark (Multi-level Cache + Anti-Stampede)
// Usage:
//   k6 run benchmark/k6/ticket-detail-read.js
//   k6 run benchmark/k6/ticket-detail-read.js -e VUS=500 -e DURATION=30s -e DETAIL_ID=3
// ============================================================

const readSuccess = new Counter('read_success');
const readError   = new Counter('read_error');
const readLatency = new Trend('read_latency_ms', true);

// ---------- Config ----------
const BASE_URL  = __ENV.BASE_URL  || 'http://localhost:8080';
const TICKET_ID = parseInt(__ENV.TICKET_ID || '1');
const DETAIL_ID = parseInt(__ENV.DETAIL_ID || '3');
const VERSION   = __ENV.VERSION   || '';
const VUS       = parseInt(__ENV.VUS       || '500');
const DURATION  = __ENV.DURATION  || '30s';

const TARGET_URL = VERSION
  ? `${BASE_URL}/api/v1/ticket/${TICKET_ID}/detail/${DETAIL_ID}?version=${VERSION}`
  : `${BASE_URL}/api/v1/ticket/${TICKET_ID}/detail/${DETAIL_ID}`;

// ---------- Scenarios ----------
export const options = {
  scenarios: {
    read_rush: {
      executor: 'constant-vus',
      vus: VUS,
      duration: DURATION,
    },
  },
  thresholds: {
    'http_req_duration': ['p(95)<200', 'p(99)<500'],
    'http_req_failed': ['rate<0.01'],
  },
  summaryTrendStats: ['min', 'med', 'avg', 'p(90)', 'p(95)', 'p(99)', 'max'],
};

// ---------- Setup: verify endpoint ----------
export function setup() {
  const res = http.get(TARGET_URL);
  const ok = check(res, { 'setup: ticket detail reachable': (r) => r.status === 200 });
  if (!ok) {
    console.error(`[SETUP FAILED] Cannot fetch ${TARGET_URL}, status=${res.status}`);
  } else {
    console.log(`[SETUP OK] url=${TARGET_URL} | vus=${VUS} | duration=${DURATION}`);
  }
}

// ---------- Main ----------
export default function () {
  const start = Date.now();
  const res   = http.get(TARGET_URL);
  readLatency.add(Date.now() - start);

  const httpOk = check(res, { 'HTTP 200': (r) => r.status === 200 });
  if (!httpOk) {
    readError.add(1);
    return;
  }

  try {
    const success = res.json('success');
    const id = res.json('result.id');
    if (success === true && id !== null && id !== undefined) {
      readSuccess.add(1);
    } else {
      readError.add(1);
    }
  } catch (_) {
    readError.add(1);
  }
}

// ---------- Summary ----------
export function handleSummary(data) {
  const m       = data.metrics;
  const success = m.read_success?.values?.count             || 0;
  const errors  = m.read_error?.values?.count               || 0;
  const total   = success + errors;
  const rps     = (m.http_reqs?.values?.rate                || 0).toFixed(1);
  const p50     = (m.http_req_duration?.values?.['med']     || 0).toFixed(1);
  const p95     = (m.http_req_duration?.values?.['p(95)']   || 0).toFixed(1);
  const p99     = (m.http_req_duration?.values?.['p(99)']   || 0).toFixed(1);

  const report = [
    '',
    '====================================================',
    `  TICKET DETAIL READ BENCHMARK`,
    '====================================================',
    `  URL            : ${TARGET_URL}`,
    `  VUs / Duration : ${VUS} / ${DURATION}`,
    `  Total requests : ${total}`,
    `  Success (200)  : ${success}`,
    `  Errors         : ${errors}`,
    `  Throughput     : ${rps} req/s`,
    `  Latency p50/95/99: ${p50} ms / ${p95} ms / ${p99} ms`,
    '====================================================',
    '',
  ].join('\n');

  return { stdout: report };
}
