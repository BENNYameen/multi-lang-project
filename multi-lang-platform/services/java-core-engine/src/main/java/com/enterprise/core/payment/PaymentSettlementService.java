package com.enterprise.core.payment;

import com.enterprise.core.order.CustomerOrder;
import com.enterprise.core.order.CustomerOrderRepository;
import com.enterprise.core.order.OrderStatus;
import com.enterprise.core.order.projection.OrderReadSummary;
import com.enterprise.core.order.projection.OrderReadSummaryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentSettlementService {

  private final PaymentRepository payments;
  private final CustomerOrderRepository orders;
  private final OrderReadSummaryRepository summaries;

  public PaymentSettlementService(
      PaymentRepository payments,
      CustomerOrderRepository orders,
      OrderReadSummaryRepository summaries) {
    this.payments = payments;
    this.orders = orders;
    this.summaries = summaries;
  }

  @Transactional
  public void settle(Long orderId) {
    CustomerOrder order = orders.findById(orderId).orElseThrow();
    Payment p = payments.findByOrder_Id(orderId).orElseThrow();
    if (p.getStatus() == PaymentStatus.COMPLETED) {
      return;
    }
    // Simulated flaky PSP — triggers DLQ path periodically
    if (orderId % 11 == 0) {
      throw new IllegalStateException("provider timeout");
    }
    p.setStatus(PaymentStatus.COMPLETED);
    p.setProviderRef("sim-" + orderId);
    order.setStatus(OrderStatus.PAID);
    payments.save(p);
    orders.save(order);
    OrderReadSummary row = summaries.findById(orderId).orElse(null);
    if (row != null) {
      row.setStatus(OrderStatus.PAID.name());
      summaries.save(row);
    }
  }
}
