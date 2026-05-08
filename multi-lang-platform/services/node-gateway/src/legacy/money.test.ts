import { describe, expect, it } from "vitest";
import { sumLineCentsCb } from "./money";

describe("legacy money", () => {
  it("sums via callback", async () => {
    await new Promise<void>((resolve, reject) => {
      sumLineCentsCb(10, 5, (err, n) => {
        try {
          expect(err).toBeNull();
          expect(n).toBe(50);
          resolve();
        } catch (e) {
          reject(e);
        }
      });
    });
  });
});
