import dotenv from "dotenv";

dotenv.config();

export const env = {
  port: Number.parseInt(process.env.PORT || "4000", 10),
  mongoUri: process.env.MONGODB_URI || "mongodb://localhost:27017/gateway_audit",
  redisUrl: process.env.REDIS_URL || "redis://127.0.0.1:6379",
  javaCoreUrl: process.env.JAVA_CORE_URL || "http://localhost:8080",
  jwtSecret:
    process.env.JWT_SECRET ||
    "dev-only-change-in-prod-use-vault-min-256-chars-please-xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx",
};
