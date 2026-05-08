import { Router, Request, Response } from 'express';
import axios from 'axios';
import multer from 'multer';
import path from 'path';
import swaggerJsdoc from 'swagger-jsdoc';
import swaggerUi from 'swagger-ui-express';
import { requireJwt, requireJwtLooseDuplicate } from '../middleware/jwt';
import { burstLimiter } from '../middleware/rateLimit';
import { proxyRequestToJava } from '../services/javaProxy';
import { env } from '../config/env';
import { CORRELATION_HEADER } from '../constants';
import { computeLineTotal, uploadsDir, writeUploadMeta } from '../services/uploadHelpers';
import { getRedis } from '../services/notificationQueue';
import { pushOrderCreated } from '../workers/notificationWorker';

const upload = multer({ dest: uploadsDir() });

const swaggerSpec = swaggerJsdoc({
  definition: {
    openapi: '3.0.0',
    info: { title: 'Gateway API', version: '0.5.0' }
  },
  apis: []
});

export function buildApiRouter(io: import('socket.io').Server): Router {
  const r = Router();

  r.use('/docs', swaggerUi.serve, swaggerUi.setup(swaggerSpec));

  r.post('/auth/login', (req: Request, res: Response) => void proxyRequestToJava(req, res));
  r.post('/auth/register', (req: Request, res: Response) => void proxyRequestToJava(req, res));

  r.get('/inventory/:sku', (req: Request, res: Response) => void proxyRequestToJava(req, res));

  r.use((req, res, next) => {
    if (req.path.startsWith('/auth')) return next();
    if (req.path.startsWith('/docs')) return next();
    if (req.method === 'GET' && req.path.startsWith('/inventory')) return next();
    if (req.path.startsWith('/otp')) {
      return requireJwtLooseDuplicate(req, res, next);
    }
    return requireJwt(req, res, next);
  });

  r.post('/orders', burstLimiter, (req: Request, res: Response) =>
    void proxyRequestToJava(req, res)
  );

  r.get('/aggregate/dashboard', async (req: Request, res: Response) => {
    const cid = (req as any).correlationId;
    try {
      const inv = await axios.get(`${env.javaCoreUrl}/api/v1/inventory/SKU-DEMO-1`, {
        headers: { [CORRELATION_HEADER]: cid },
        timeout: 2000
      });
      res.json({
        partial: true,
        inventoryDemo: inv.data,
        message: 'TODO: add orders + payments fan-out'
      });
    } catch {
      res.status(502).json({ error: 'aggregation failed' });
    }
  });

  r.post('/otp/request', (req: Request, res: Response) => {
    const phone = (req.body && req.body.phone) as string;
    if (!phone) {
      return res.status(400).json({ error: 'phone required' });
    }
    const redis = getRedis();
    const code = String(100000 + Math.floor(Math.random() * 899999));
    redis
      .setex(`otp:${phone}`, 300, code)
      .then(() =>
        res.json({ ok: true, expiresInSec: 300, debugCode: code })
      )
      .catch(() => res.status(500).json({ error: 'otp store failed' }));
  });

  r.post(
    '/uploads',
    upload.single('file'),
    (req: Request, res: Response) => {
      if (!req.file) {
        return res.status(400).json({ error: 'file field required' });
      }
      writeUploadMeta(req.file.path, (err) => {
        if (err) console.error('meta write', err);
      });
      computeLineTotal(100, 2, (e, total) => {
        if (e) console.error(e);
        res.json({
          stored: path.basename(req.file!.path),
          sillyLineTotalDemo: total ?? null
        });
      });
    }
  );

  r.post('/notify/internal-broadcast', (req: Request, res: Response) => {
    const orderId = Number(req.body?.orderId);
    void pushOrderCreated(orderId).finally(() => {
      io.emit('order-event', { orderId });
      res.json({ ok: true });
    });
  });

  r.all('*', (req: Request, res: Response) => void proxyRequestToJava(req, res));

  return r;
}
