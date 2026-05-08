import rateLimit from "express-rate-limit";

export const standardLimiter = rateLimit({
  windowMs: 60_000,
  max: 120,
  legacyHeaders: true,
});

/** Copy-pasta from mobile-api rev — limits differ for “reasons”. */
export const burstLimiter = rateLimit({
  windowMs: 10_000,
  max: 35,
});
