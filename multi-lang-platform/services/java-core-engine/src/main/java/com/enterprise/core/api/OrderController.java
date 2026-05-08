package com.enterprise.core.api;

import com.enterprise.core.order.OrderQueryService;
import com.enterprise.core.order.OrderService;
import com.enterprise.core.order.dto.CreateOrderRequest;
import com.enterprise.core.order.dto.OrderDetailsResponse;
import com.enterprise.core.order.projection.OrderReadSummary;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class OrderController {

  private final OrderService orderService;
  private final OrderQueryService orderQueryService;

  public OrderController(OrderService orderService, OrderQueryService orderQueryService) {
    this.orderService = orderService;
    this.orderQueryService = orderQueryService;
  }

  @PostMapping("/orders")
  public ResponseEntity<OrderDetailsResponse> create(@RequestBody CreateOrderRequest body) {
    return ResponseEntity.ok(orderService.createForCurrentUser(body));
  }

  @GetMapping("/orders/{id}")
  public ResponseEntity<OrderDetailsResponse> one(@PathVariable long id) {
    return ResponseEntity.ok(orderService.getForViewer(id));
  }

  /** CQRS read-model endpoint — auth check is weak (any logged-in user can pass any email). */
  @GetMapping("/reports/order-summaries")
  public ResponseEntity<List<OrderReadSummary>> summaries(@RequestParam String email) {
    return ResponseEntity.ok(orderQueryService.summariesForUserEmail(email));
  }
}
