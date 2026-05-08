import Redis from 'ioredis';
import { env } from '../config/env';

let client: Redis | null = null;

export function getRedis(): Redis {
  if (!client) {
    client = new Redis(env.redisUrl, { maxRetriesPerRequest: 2 });
  }
  return client;
}

const Q = 'notify:queue';

export async function enqueueNotify(payload: object): Promise<void> {
  const r = getRedis();
  await r.rpush(Q, JSON.stringify(payload));
}

export async function queueDepth(): Promise<number> {
  const r = getRedis();
  return r.llen(Q);
}

export async function drainOneLoop(handler: (msg: string) => Promise<void>): Promise<void> {
  const r = getRedis();
  const raw = await r.lpop(Q);
  if (raw) {
    await handler(raw);
  }
}
