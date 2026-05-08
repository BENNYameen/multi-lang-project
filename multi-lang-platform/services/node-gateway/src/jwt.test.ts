import jwt from "jsonwebtoken";
import { describe, expect, it } from "vitest";
import { env } from "./config/env";

describe("jwt middleware surface", () => {
  it("signs and verifies", () => {
    const t = jwt.sign({ role: "BUYER" }, env.jwtSecret, { subject: "u1@x.com" });
    const v = jwt.verify(t, env.jwtSecret) as jwt.JwtPayload;
    expect(v.sub).toBe("u1@x.com");
  });
});
