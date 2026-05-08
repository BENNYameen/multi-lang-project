package com.enterprise.core.order.dto;

import com.enterprise.core.order.OrderStatus;
import java.util.List;

public record OrderDetailsResponse(
    long id, long userId, OrderStatus status, long totalCents, List<Line> lines) {

  public record Line(String sku, int qty, long unitPriceCents) {}
}
