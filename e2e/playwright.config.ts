import { defineConfig } from "@playwright/test";

export default defineConfig({
  testDir: "./tests",
  timeout: 30_000,
  retries: process.env.CI ? 1 : 0,
  reporter: [["list"]],
  use: {
    baseURL: process.env.E2E_BASE_URL || "http://127.0.0.1:18080",
    headless: true,
  },
  webServer: {
    command: "node ./scripts/start-e2e-stack.mjs",
    url: "http://127.0.0.1:18080/api/health",
    reuseExistingServer: !process.env.CI,
    timeout: 60_000,
  },
});
