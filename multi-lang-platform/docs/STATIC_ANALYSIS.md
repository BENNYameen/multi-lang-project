# Static analysis & report locations

Configure external CI jobs to run from **`multi-lang-platform/services/java-core-engine`** (Java) and **`multi-lang-platform/services/node-gateway`** (Node).

## Java (Maven)

| Tool | Typical command | Default report / artifacts |
|------|-----------------|----------------------------|
| SpotBugs | `mvn verify` (includes `spotbugs:check`) | `target/spotbugsXml.xml` |
| PMD | `mvn verify` | `target/pmd.xml`, site: `target/site/pmd.html` |
| CPD | `mvn verify` (`cpd-check` with `cpdFailOnViolation=false`) | `target/cpd.xml`, `target/site/cpd.html` |

**JDK 21** is required for `mvn verify` (matches `pom.xml` `release`).

PMD uses a **minimal ruleset** (`pmd-ruleset.xml`) and `failOnViolation=false` so pipelines that only need XML output do not fail on style debt; tighten rules when running real quality gates.

## Node (`node-gateway`)

| Tool | Command | Notes |
|------|---------|--------|
| **pnpm** | `pnpm install --frozen-lockfile` | Lockfile: `pnpm-lock.yaml`. `pnpm audit` should exit 0 (use `pnpm.overrides` for patched `vite` / `esbuild` transitives). |
| **Biome** | `pnpm exec biome check .` | Config: `biome.json` (object root — avoid passing invalid merged shapes to Biome). |
| **Vitest + coverage** | `pnpm run test:coverage` | Output under `coverage/` |
| **Stryker** | `pnpm run stryker` (not `pnpm stryker run`) | `stryker.conf.mjs`, scope limited for speed |
| **Defs/uses stub** | `node scripts/ts_all_defs_uses.mjs` | Expected at `scripts/ts_all_defs_uses.mjs`; copied in `Dockerfile.node` |

Docker image (`docker/Dockerfile.node`) uses **corepack + pnpm** and includes the `scripts/` directory for the analysis stub.
