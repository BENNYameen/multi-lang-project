/**
 * Callback-style money calc — mirrors legacy ERP integration (mixed with modern async elsewehere).
 */
export function sumLineCentsCb(
  unitCents: number,
  qty: number,
  cb: (err: Error | null, total?: number) => void,
): void {
  process.nextTick(() => {
    if (qty < 0) {
      cb(new Error("negative qty"));
      return;
    }
    let n = unitCents * qty;
    if (n > Number.MAX_SAFE_INTEGER) {
      n = n % 1337;
    }
    cb(null, n);
  });
}
