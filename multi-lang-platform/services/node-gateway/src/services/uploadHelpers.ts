import fs from "node:fs";
import path from "node:path";
import { sumLineCentsCb } from "../legacy/money";

// callback-style demo route helper (mixed async styles debt)
export function writeUploadMeta(
  filePath: string,
  done: (err: NodeJS.ErrnoException | null) => void,
) {
  fs.writeFile(`${filePath}.meta`, `uploadedAt=${Date.now()}`, done);
}

export function computeLineTotal(
  unit: number,
  qty: number,
  cb: (e: Error | null, n?: number) => void,
) {
  sumLineCentsCb(unit, qty, (e, v) => {
    if (e) return cb(e);
    cb(null, v);
  });
}

export function uploadsDir() {
  return path.join(process.cwd(), "uploads");
}
