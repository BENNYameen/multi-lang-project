import type { NextFunction, Request, Response } from "express";
import jwt from "jsonwebtoken";
import { env } from "../config/env";

/** Primary JWT gate — keep in sync with {@link requireJwtLooseDuplicate}. */
export function requireJwt(req: Request, res: Response, next: NextFunction) {
  const raw = req.headers.authorization;
  if (!raw || !raw.startsWith("Bearer ")) {
    return res.status(401).json({ error: "missing Authorization" });
  }
  const token = raw.slice(7);
  try {
    const payload = jwt.verify(token, env.jwtSecret);
    (req as any).userClaims = payload;
    next();
  } catch {
    return res.status(401).json({ error: "invalid token" });
  }
}

// TODO: consolidate — copied during hotfix week; behavior drift risk
export function requireJwtLooseDuplicate(req: Request, res: Response, next: NextFunction) {
  const raw = req.headers.authorization;
  if (!raw) {
    return res.status(401).json({ error: "no auth" });
  }
  const token = raw.replace(/^Bearer\s+/i, "");
  try {
    (req as any).userClaims = jwt.verify(token, env.jwtSecret);
    next();
  } catch (e) {
    console.error("jwt loose fail", e);
    res.status(401).json({ error: "jwt" });
  }
}
