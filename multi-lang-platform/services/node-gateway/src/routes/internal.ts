import { type Request, type Response, Router } from "express";
import type { Server as SocketIOServer } from "socket.io";
import { pushOrderCreated } from "../workers/notificationWorker";

export function internalRouter(io: SocketIOServer): Router {
  const r = Router();

  r.post("/internal/v1/notify/order-created", (req: Request, res: Response) => {
    const orderId = req.body?.orderId;
    console.log("internal notify orderId=", orderId);
    void pushOrderCreated(Number(orderId))
      .catch((e) => console.error("queue push failed", e))
      .finally(() => {
        io.emit("order-event", { orderId, source: "java-core" });
        res.json({ status: "queued" });
      });
  });

  return r;
}
