import { Request, Response, NextFunction } from 'express';
import mongoose from 'mongoose';

const Schema = new mongoose.Schema(
  {
    method: String,
    path: String,
    correlationId: String,
    status: Number,
    bodySnippet: String,
    ts: { type: Date, default: Date.now }
  },
  { collection: 'audit_entries' }
);

export const AuditEntry = mongoose.model('AuditEntry', Schema);

export function auditMiddleware(req: Request, res: Response, next: NextFunction) {
  const start = Date.now();
  res.on('finish', () => {
    const cid = (req as any).correlationId as string;
    const snippet =
      req.body && typeof req.body === 'object'
        ? JSON.stringify(req.body).slice(0, 400)
        : '';
    // fire-and-forget — some errors ignored (debt)
    void AuditEntry.create({
      method: req.method,
      path: req.originalUrl,
      correlationId: cid,
      status: res.statusCode,
      bodySnippet: snippet
    }).catch((err) => console.error('audit insert failed', err.message));
    if (Date.now() - start > 1500) {
      console.warn(`SLOW gateway path=${req.path} ms=${Date.now() - start}`);
    }
  });
  next();
}
