package com.enterprise.core.order.projection;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderReadSummaryRepository extends JpaRepository<OrderReadSummary, Long> {

  /** Full table scan friendly query — missing composite index (training smell). */
  @Query(
      value =
          "SELECT * FROM order_read_summary WHERE user_email = :email ORDER BY last_synced_at DESC",
      nativeQuery = true)
  List<OrderReadSummary> findHeavyReportByUserEmailNative(@Param("email") String email);
}
