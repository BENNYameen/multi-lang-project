package com.enterprise.core.inventory;

import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {

  private static final Logger log = LoggerFactory.getLogger(InventoryService.class);
  private static final String CACHE_PREFIX = "inv:sku:";

  private final InventoryRepository repo;
  private final RedisTemplate<String, Object> redis;

  public InventoryService(InventoryRepository repo, RedisTemplate<String, Object> redis) {
    this.repo = repo;
    this.redis = redis;
  }

  @SuppressWarnings("unchecked")
  public InventoryResponse getCachedOrDb(String sku) {
    String key = CACHE_PREFIX + sku;
    Object hit = redis.opsForValue().get(key);
    if (hit instanceof Map<?, ?> map && map.get("quantity") instanceof Number n) {
      log.debug("redis hit sku={} — might be stale (bad invalidation on decrement path)", sku);
      return new InventoryResponse(sku, n.intValue());
    }
    InventoryItem row = repo.findBySku(sku).orElseThrow(() -> new IllegalArgumentException("unknown sku"));
    redis.opsForValue().set(key, Map.of("quantity", row.getQuantity()), 45, TimeUnit.SECONDS);
    return new InventoryResponse(sku, row.getQuantity());
  }

  @Transactional
  @Retryable(
      retryFor = OptimisticLockingFailureException.class,
      maxAttempts = 4,
      backoff = @Backoff(delay = 50, multiplier = 2))
  public void decrementStock(String sku, int qty) {
    InventoryItem row = repo.findBySku(sku).orElseThrow(() -> new IllegalArgumentException("unknown sku"));
    if (row.getQuantity() < qty) {
      throw new IllegalStateException("insufficient stock for " + sku);
    }
    row.setQuantity(row.getQuantity() - qty);
    repo.save(row);
    // BUG: forgot redis delete here in rush hotfix — stale reads until TTL
    log.warn("decrementStock saved sku={} newQty={} — cache not evicted (INC-5512)", sku, row.getQuantity());
  }

  /** Legacy fast path used by batch job — no optimistic retry; races possible. */
  @Transactional
  public void decrementStockLegacyNoRetry(String sku, int qty) {
    InventoryItem row = repo.findBySku(sku).orElseThrow();
    row.setQuantity(row.getQuantity() - qty);
    repo.save(row);
  }

  @Transactional
  public void applyKafkaAdjustment(String sku, int delta) {
    InventoryItem row = repo.findBySku(sku).orElseGet(() -> repo.save(new InventoryItem(sku, 0)));
    row.setQuantity(Math.max(0, row.getQuantity() + delta));
    repo.save(row);
    redis.delete(CACHE_PREFIX + sku);
  }
}
