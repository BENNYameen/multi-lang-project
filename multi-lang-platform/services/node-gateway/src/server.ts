import http from "node:http";
import cors from "cors";
import express from "express";
import helmet from "helmet";
import mongoose from "mongoose";
import { Server } from "socket.io";
import { env } from "./config/env";
import { correlationMiddleware } from "./middleware/correlation";
import { standardLimiter } from "./middleware/rateLimit";
import { auditMiddleware } from "./models/auditEntry";
import { buildApiRouter } from "./routes/api";
import { internalRouter } from "./routes/internal";
import { getRedis } from "./services/notificationQueue";
import { startBackgroundWorkers } from "./workers/notificationWorker";

async function main() {
  await mongoose.connect(env.mongoUri);
  getRedis()
    .ping()
    .catch((e) => console.warn("redis ping failed", (e as Error).message));

  const app = express();
  const server = http.createServer(app);
  const io = new Server(server, { cors: { origin: "*" } });

  app.use(helmet({ contentSecurityPolicy: false }));
  app.use(cors());
  app.use(correlationMiddleware);
  app.use(standardLimiter);
  app.use(express.json({ limit: "2mb" }));

  app.get("/health", (_req, res) => {
    res.json({ status: "UP", service: "node-gateway" });
  });

  app.use(auditMiddleware);

  app.use(internalRouter(io));
  app.use("/api/v1", buildApiRouter(io));

  io.on("connection", (sock) => {
    console.log("socket connected", sock.id);
  });

  startBackgroundWorkers();

  server.listen(env.port, () => {
    console.log("node-gateway listening", env.port);
  });
}

main().catch((e) => {
  console.error(e);
  process.exit(1);
});
