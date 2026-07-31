import http from 'k6/http';
import { check, sleep } from 'k6';

// 100 Virtual Users (VUs) running continuously for 1 minute
export const options = {
  stages: [
    { duration: '10s', target: 100 }, // Ramp up to 100 VUs
    { duration: '45s', target: 100 }, // Sustained load at 100 VUs
    { duration: '5s',  target: 0 },   // Ramp down
  ],
  thresholds: {
    http_req_duration: ['p(95)<500', 'p(99)<1500'], // 95% < 500ms, 99% < 1.5s
    http_req_failed: ['rate<0.01'],                 // Error rate < 1%
  },
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';

export default function () {
  // Test 1: Health check
  const resHealth = http.get(`${BASE_URL}/api/health`);
  check(resHealth, {
    'health status is 200': (r) => r.status === 200,
  });

  // Test 2: Study Comparison analytics
  const resStudy = http.get(`${BASE_URL}/api/study/comparison`);
  check(resStudy, {
    'study status is 200': (r) => r.status === 200,
    'response time < 500ms': (r) => r.timings.duration < 500,
  });

  // Test 3: Fetch active patients
  const resPatients = http.get(`${BASE_URL}/api/doctor/patients`);
  check(resPatients, {
    'patients status is 200': (r) => r.status === 200,
  });

  sleep(0.5); // Short pause between virtual user iterations
}
