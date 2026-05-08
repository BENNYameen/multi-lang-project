import { drainOneLoop, enqueueNotify, queueDepth } from "../services/notificationQueue";

export function startBackgroundWorkers(): NodeJS.Timeout {
  return setInterval(() => {
    void drainOneLoop(async (raw) => {
      console.log("NOTIFY_WORKER processed", raw.slice(0, 120));
    }).catch((e) => console.error("worker drain error", e));
    void queueDepth()
      .then((d) => {
        if (d > 50) console.warn("NOTIFY_QUEUE_DEPTH", d);
      })
      .catch(() => {});
  }, 8000);
}

export async function pushOrderCreated(orderId: number): Promise<void> {
  await enqueueNotify({ type: "ORDER_CREATED", orderId, ts: Date.now() });
}
