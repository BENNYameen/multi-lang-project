/**
 * @type {import('@stryker-mutator/api/core').StrykerOptions}
 */
export default {
  packageManager: "pnpm",
  tempDirName: "stryker-tmp",
  plugins: ["@stryker-mutator/vitest-runner"],
  testRunner: "vitest",
  testRunnerNodeArgs: ["--no-warnings"],
  ignoreStatic: true,
  coverageAnalysis: "perTest",
  checkers: [],
  tsconfigFile: "tsconfig.json",
  reporters: ["progress", "clear-text"],
  concurrency: 2,
  mutate: ["src/legacy/money.ts", "src/config/env.ts"],
  vitest: {
    configFile: "vitest.config.ts",
  },
  thresholds: { high: 100, low: 40, break: 0 },
  timeoutMS: 120000,
};
