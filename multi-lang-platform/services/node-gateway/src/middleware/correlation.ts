import type { NextFunction, Request, Response } from "express";
import { v4 as uuid } from "uuid";
import { CORRELATION_HEADER } from "../constants";

export function correlationMiddleware(req: Request, res: Response, next: NextFunction) {
  let cid = req.header(CORRELATION_HEADER);
  if (!cid) {
    cid = uuid();
  }
  (req as any).correlationId = cid;
  res.setHeader(CORRELATION_HEADER, cid);
  next();
}
