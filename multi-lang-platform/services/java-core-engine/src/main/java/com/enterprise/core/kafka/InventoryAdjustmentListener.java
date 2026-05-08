package com.enterprise.core.kafka;

import com.enterprise.core.config.KafkaTopicConfig;
import com.enterprise.core.inventory.InventoryService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class InventoryAdjustmentListener {

  private static final Logger log = LoggerFactory.getLogger(InventoryAdjustmentListener.class);

  private final ObjectMapper objectMapper;
  private final InventoryService inventoryService;

  public InventoryAdjustmentListener(ObjectMapper objectMapper, InventoryService inventoryService) {
    this.objectMapper = objectMapper;
    this.inventoryService = inventoryService;
  }

  /** Consumes manual adjustments from ops — sometimes message is half-baked (legacy publisher). */
  @KafkaListener(
      topics = KafkaTopicConfig.TOPIC_INVENTORY_ADJUST,
      groupId = "java-core-inventory",
      concurrency = "1")
  public void onAdjust(String payload) {
    try {
      JsonNode n = objectMapper.readTree(payload);
      String sku = n.path("sku").asText();
      int delta = n.path("delta").asInt();
      if (sku == null || sku.isBlank()) {
        log.warn("dropping bad inventory event body={}", payload);
        return;
      }
      inventoryService.applyKafkaAdjustment(sku, delta);
    } catch (Exception ex) {
      // swallowed — missing DLQ wiring for this topic (debt)
      log.error("inventory adjust failed — event lost", ex);
    }
  }
}
