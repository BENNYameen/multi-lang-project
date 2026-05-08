import axios, { type AxiosRequestConfig, type Method } from "axios";
import type { Request, Response } from "express";
import { env } from "../config/env";
import { CORRELATION_HEADER } from "../constants";

export async function proxyRequestToJava(req: Request, res: Response): Promise<void> {
  const targetPath = req.originalUrl;
  const url = `${env.javaCoreUrl}${targetPath}`;
  const cid = (req as any).correlationId as string;

  const cfg: AxiosRequestConfig = {
    method: req.method as Method,
    url,
    data: req.body,
    params: req.query,
    timeout: 3500,
    validateStatus: () => true,
    headers: {
      [CORRELATION_HEADER]: cid,
      "Content-Type": req.headers["content-type"] || "application/json",
    },
  };
  if (req.headers.authorization) {
    cfg.headers!.Authorization = req.headers.authorization;
  }

  try {
    const r = await axios(cfg);
    res.status(r.status);
    for (const k of Object.keys(r.headers)) {
      if (k.toLowerCase() === "transfer-encoding") continue;
      const v = r.headers[k];
      if (v) res.setHeader(k, v as string);
    }
    res.send(r.data);
  } catch (err: any) {
    if (err.code === "ECONNABORTED") {
      res.status(504).json({ error: "java timeout", correlationId: cid });
      return;
    }
    res.status(502).json({ error: "java unreachable", correlationId: cid });
  }
}
