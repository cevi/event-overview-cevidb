import { defineConfig, devices } from '@playwright/test';

// Smoke tests against the deployed application, see e2e-prod/smoke.spec.ts.
// Kept apart from playwright.config.ts, whose specs assert on the fixture data
// of the backend's fake-Hitobito mode and can't run against real data.
export default defineConfig({
  testDir: './e2e-prod',
  fullyParallel: true,
  forbidOnly: !!process.env.CI,
  retries: process.env.CI ? 2 : 0,
  reporter: [
    ['list'],
    ['html', { open: 'never' }],
    ...(process.env.CI ? [['github'] as const] : []),
  ],
  // real network and backend, hence more generous than the default of 5s
  expect: { timeout: 15_000 },
  use: {
    baseURL: process.env.BASE_URL ?? 'https://events.cevi.tools',
    trace: 'retain-on-failure',
  },
  projects: [
    {
      name: 'chromium',
      // "/" redirects to the language of the browser
      use: { ...devices['Desktop Chrome'], locale: 'de-CH' },
    },
  ],
});
