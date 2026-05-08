package com.enterprise.core.order.projection;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "order_read_summary")
public class OrderReadSummary {

  @Id
  @Column(name = "order_id")
  private Long orderId;

  @Column(name = "user_email", nullable = false)
  private String userEmail;

  @Column(nullable = false)
  private String status;

  @Column(name = "line_count", nullable = false)
  private int lineCount;

  @Column(name = "last_synced_at", nullable = false)
  private Instant lastSyncedAt = Instant.now();

  protected OrderReadSummary() {}

  public Long getOrderId() {
    return orderId;
  }

  public String getUserEmail() {
    return userEmail;
  }

  public String getStatus() {
    return status;
  }

  public int getLineCount() {
    return lineCount;
  }

  public Instant getLastSyncedAt() {
    return lastSyncedAt;
  }

  public void setOrderId(Long orderId) {
    this.orderId = orderId;
  }

  public void setUserEmail(String userEmail) {
    this.userEmail = userEmail;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public void setLineCount(int lineCount) {
    this.lineCount = lineCount;
  }

  public void setLastSyncedAt(Instant lastSyncedAt) {
    this.lastSyncedAt = lastSyncedAt;
  }
}
