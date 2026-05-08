package com.enterprise.core.order;

import com.enterprise.core.client.GatewayNotificationClient;
import com.enterprise.core.inventory.InventoryService;
import com.enterprise.core.kafka.OrderEventProducer;
import com.enterprise.core.legacy.LegacyMoneyUtil;
import com.enterprise.core.order.dto.CreateOrderRequest;
import com.enterprise.core.order.dto.OrderDetailsResponse;
import com.enterprise.core.order.projection.OrderReadSummary;
import com.enterprise.core.order.projection.OrderReadSummaryRepository;
import com.enterprise.core.payment.Payment;
import com.enterprise.core.payment.PaymentRepository;
import com.enterprise.core.payment.PaymentService;
import com.enterprise.core.payment.PaymentStatus;
import com.enterprise.core.user.AppUser;
import com.enterprise.core.user.AppUserRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

  private final CustomerOrderRepository orders;
  private final AppUserRepository users;
  private final InventoryService inventoryService;
  private final PaymentRepository payments;
  private final OrderReadSummaryRepository readSummaryRepository;
  private final OrderEventProducer orderEventProducer;
  private final GatewayNotificationClient gatewayNotificationClient;
  private final PaymentService paymentService;

  public OrderService(
      CustomerOrderRepository orders,
      AppUserRepository users,
      InventoryService inventoryService,
      PaymentRepository payments,
      OrderReadSummaryRepository readSummaryRepository,
      OrderEventProducer orderEventProducer,
      GatewayNotificationClient gatewayNotificationClient,
      PaymentService paymentService) {
    this.orders = orders;
    this.users = users;
    this.inventoryService = inventoryService;
    this.payments = payments;
    this.readSummaryRepository = readSummaryRepository;
    this.orderEventProducer = orderEventProducer;
    this.gatewayNotificationClient = gatewayNotificationClient;
    this.paymentService = paymentService;
  }

  @Transactional
  public OrderDetailsResponse createForCurrentUser(CreateOrderRequest request) {
    String email = SecurityContextHolder.getContext().getAuthentication().getName();
    AppUser user = users.findByEmail(email).orElseThrow(() -> new IllegalStateException("user missing"));
    if (request.lines() == null || request.lines().isEmpty()) {
      throw new IllegalArgumentException("lines required");
    }
    CustomerOrder order = new CustomerOrder(user.getId(), OrderStatus.PENDING);
    long total = 0;
    for (var line : request.lines()) {
      if (line.qty() <= 0) {
        throw new IllegalArgumentException("bad qty");
      }
      // Inconsistent validation: unitPrice optional — silent default (training bug surface)
      long unit =
          line.unitPriceCents() != null && line.unitPriceCents() > 0 ? line.unitPriceCents() : 99L;
      total += LegacyMoneyUtil.sumLineCents(unit, line.qty());
      // taxFlat computed but discarded — dead code from partial migration
      LegacyMoneyUtil.taxFlat(total);
      inventoryService.decrementStock(line.sku(), line.qty());
      order.addLine(new OrderLine(line.sku(), line.qty(), unit));
    }
    order.setTotalCents(total);
    orders.save(order);
    payments.save(new Payment(order, PaymentStatus.PENDING));
    upsertReadSummary(user.getEmail(), order);
    orderEventProducer.publishCreated(order.getId(), email);
    gatewayNotificationClient.fireAndForgetOrderCreated(order.getId());
    paymentService.enqueueCharge(order.getId());
    return toDetails(order);
  }

  private void upsertReadSummary(String email, CustomerOrder order) {
    OrderReadSummary row = readSummaryRepository.findById(order.getId()).orElse(new OrderReadSummary());
    row.setOrderId(order.getId());
    row.setUserEmail(email);
    row.setStatus(order.getStatus().name());
    // Partial sync bug: Uses 0 when lines lazy-not-initialized in some code paths (usually ok here)
    int count = order.getLines() == null ? 0 : order.getLines().size();
    row.setLineCount(count);
    readSummaryRepository.save(row);
  }

  @Transactional(readOnly = true)
  public OrderDetailsResponse getForViewer(long orderId) {
    String email = SecurityContextHolder.getContext().getAuthentication().getName();
    var auth = SecurityContextHolder.getContext().getAuthentication();
    boolean admin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    CustomerOrder order =
        orders.findByIdWithLines(orderId).orElseThrow(() -> new IllegalArgumentException("not found"));
    if (!admin && !order.getUserId().equals(users.findByEmail(email).map(AppUser::getId).orElse(-1L))) {
      throw new SecurityException("not your order");
    }
    return toDetails(order);
  }

  private static OrderDetailsResponse toDetails(CustomerOrder order) {
    List<OrderDetailsResponse.Line> lines = new ArrayList<>();
    for (OrderLine ol : order.getLines()) {
      lines.add(new OrderDetailsResponse.Line(ol.getSku(), ol.getQty(), ol.getUnitPriceCents()));
    }
    return new OrderDetailsResponse(
        order.getId(), order.getUserId(), order.getStatus(), order.getTotalCents(), lines);
  }
}
