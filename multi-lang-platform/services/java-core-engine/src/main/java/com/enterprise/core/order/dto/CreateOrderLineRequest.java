package com.enterprise.core.order.dto;

public record CreateOrderLineRequest(String sku, int qty, Long unitPriceCents) {}
