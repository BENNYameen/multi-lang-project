package com.enterprise.core.kafka;

import com.enterprise.core.config.KafkaTopicConfig;
import com.enterprise.core.payment.PaymentSettlementService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class PaymentCommandsListener {

  private static final Logger log = LoggerFactory.getLogger(PaymentCommandsListener.class);

  private final ObjectMapper objectMapper;
  private final PaymentSettlementService settlementService;
  private final KafkaTemplate<String, String> kafkaTemplate;

  public PaymentCommandsListener(
      ObjectMapper objectMapper,
      PaymentSettlementService settlementService,
      KafkaTemplate<String, String> kafkaTemplate) {
    this.objectMapper = objectMapper;
    this.settlementService = settlementService;
    this.kafkaTemplate = kafkaTemplate;
  }

  @KafkaListener(
      topics = KafkaTopicConfig.TOPIC_PAYMENT_COMMANDS,
      groupId = "java-core-payments",
      concurrency = "1")
  public void onMessage(String payload) {
    try {
      JsonNode root = objectMapper.readTree(payload);
      long orderId = root.path("orderId").asLong();
      if (orderId <= 0) {
        throw new IllegalArgumentException("bad order id");
      }
      settlementService.settle(orderId);
    } catch (Exception ex) {
      log.error("payment command failed partial=true err={}", ex.getMessage());
      kafkaTemplate.send(KafkaTopicConfig.TOPIC_DLQ_PAYMENT, payload);
    }
  }
}
