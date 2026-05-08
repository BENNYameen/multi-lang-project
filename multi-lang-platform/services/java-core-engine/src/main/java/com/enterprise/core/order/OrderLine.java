package com.enterprise.core.order;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "order_lines")
public class OrderLine {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "order_id")
  private CustomerOrder order;

  @Column(nullable = false, length = 64)
  private String sku;

  @Column(nullable = false)
  private int qty;

  @Column(name = "unit_price_cents", nullable = false)
  private long unitPriceCents;

  protected OrderLine() {}

  public OrderLine(String sku, int qty, long unitPriceCents) {
    this.sku = sku;
    this.qty = qty;
    this.unitPriceCents = unitPriceCents;
  }

  public Long getId() {
    return id;
  }

  public void setOrder(CustomerOrder order) {
    this.order = order;
  }

  public String getSku() {
    return sku;
  }

  public int getQty() {
    return qty;
  }

  public long getUnitPriceCents() {
    return unitPriceCents;
  }

  public long lineTotalCents() {
    return unitPriceCents * qty;
  }
}
