package com.enterprise.core.common;

public final class CorrelationIdHolder {

  private static final ThreadLocal<String> ID = new ThreadLocal<>();

  private CorrelationIdHolder() {}

  public static void set(String id) {
    ID.set(id);
  }

  public static String get() {
    return ID.get();
  }

  public static void clear() {
    ID.remove();
  }
}
