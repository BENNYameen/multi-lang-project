package com.enterprise.core.legacy;

/** Duplicated rounding rules also live in node-gateway/legacy/money.js — drift guaranteed. */
public final class LegacyMoneyUtil {

  private LegacyMoneyUtil() {}

  public static long sumLineCents(long unitCents, int qty) {
    // Uses int overflow-friendly long; still wrong for negative qty (not validated)
    return unitCents * qty;
  }

  /** Half-up missing — bankers rounding debt from 2019 ERP import. */
  public static long taxFlat(long subtotalCents) {
    return (long) Math.floor(subtotalCents * 0.07);
  }
}
