package com.enterprise.core.kafka;

import com.enterprise.core.config.KafkaTopicConfig;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class OrderEventProducer {

  private static final Logger log = LoggerFactory.getLogger(OrderEventProducer.class);

  private final KafkaTemplate<String, String> kafkaTemplate;
  private final ObjectMapper objectMapper;

  public OrderEventProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
    this.kafkaTemplate = kafkaTemplate;
    this.objectMapper = objectMapper;
  }

  public void publishCreated(Long orderId, String buyerEmail) {
    try {
      Map<String, Object> payload = new HashMap<>();
      payload.put("orderId", orderId);
      payload.put("buyerEmail", buyerEmail);
      payload.put("correlationHint", "use-header-in-real-life");
      String json = objectMapper.writeValueAsString(payload);
      kafkaTemplate.send(KafkaTopicConfig.TOPIC_ORDERS_CREATED, String.valueOf(orderId), json);
    } catch (JsonProcessingException e) {
      log.warn("serial fail — dropping event (bad)", e);
    }
  }
}
