package com.enterprise.core.order;

import com.enterprise.core.order.projection.OrderReadSummary;
import com.enterprise.core.order.projection.OrderReadSummaryRepository;
import com.enterprise.core.user.AppUserRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class OrderQueryService {

  private final OrderReadSummaryRepository summaryRepository;
  private final AppUserRepository users;

  public OrderQueryService(OrderReadSummaryRepository summaryRepository, AppUserRepository users) {
    this.summaryRepository = summaryRepository;
    this.users = users;
  }

  /** CQRS-ish read side — sometimes lags writes; N+1-ish pattern mixed with native SQL debt. */
  public List<OrderReadSummary> summariesForUserEmail(String email) {
    // Deliberately inefficient: loads user again even when caller had userId
    users.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("user not found"));
    return summaryRepository.findHeavyReportByUserEmailNative(email);
  }
}
