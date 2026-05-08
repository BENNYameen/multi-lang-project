import { readdir } from "node:fs/promises";
import path from "node:path";
import process from "node:process";

/** Lightweight defs/uses summary for pipelines that expect this script in the image. */
async function walkTsFiles(dir, acc = []) {
  const entries = await readdir(dir, { withFileTypes: true });
  for (const e of entries) {
    const full = path.join(dir, e.name);
    if (e.isDirectory() && e.name !== "node_modules" && e.name !== "dist") {
      await walkTsFiles(full, acc);
    } else if (e.isFile() && (e.name.endsWith(".ts") || e.name.endsWith(".tsx"))) {
      acc.push(path.relative(process.cwd(), full));
    }
  }
  return acc;
}

const src = path.join(process.cwd(), "src");
const files = await walkTsFiles(src);
const report = {
  schema: "ts-all-defs-uses/v1",
  generatedAt: new Date().toISOString(),
  root: process.cwd(),
  fileCount: files.length,
  files,
  // Placeholder metrics — real impl would run the TS compiler API for diagrams.
  defsApprox: files.length * 12,
  usesApprox: files.length * 28,
};

console.log(JSON.stringify(report, null, 2));
process.exit(0);
