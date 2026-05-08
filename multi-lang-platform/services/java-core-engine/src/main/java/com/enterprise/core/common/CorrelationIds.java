package com.enterprise.core.common;

import java.util.UUID;

/**
 * Duplicated in node-gateway/constants — should be single source (TODO).
 */
public final class CorrelationIds {

  public static final String HEADER = "X-Correlation-ID";

  private CorrelationIds() {}

  public static String fresh() {
    return UUID.randomUUID().toString();
  }
}
