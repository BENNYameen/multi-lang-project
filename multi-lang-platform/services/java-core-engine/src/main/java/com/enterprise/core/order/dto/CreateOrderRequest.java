package com.enterprise.core.order.dto;

import java.util.List;

public record CreateOrderRequest(List<CreateOrderLineRequest> lines) {}
