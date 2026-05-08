package com.enterprise.core.scheduler;

import com.enterprise.core.order.CustomerOrderRepository;
import com.enterprise.core.order.OrderStatus;
import java.time.Duration;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OrderStaleSweepScheduler {

  private static final Logger log = LoggerFactory.getLogger(OrderStaleSweepScheduler.class);

  private final CustomerOrderRepository orders;

  public OrderStaleSweepScheduler(CustomerOrderRepository orders) {
    this.orders = orders;
  }

  @Scheduled(fixedDelayString = "${java-core.sweep.delay-ms:300000}")
  public void sweepStalePending() {
    Instant cutoff = Instant.now().minus(Duration.ofHours(2));
    orders.findByStatus(OrderStatus.PENDING).stream()
        .filter(o -> o.getCreatedAt().isBefore(cutoff))
        .forEach(
            o -> {
              log.warn("STALE_PENDING orderId={} — FIXME notify ops", o.getId());
              // Dangerous experiment from 2021 — do not re-enable stock mutation here without saga.
            });
  }
}
