package com.enterprise.core.payment;

import com.enterprise.core.config.KafkaTopicConfig;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {

  private final KafkaTemplate<String, String> kafkaTemplate;
  private final ObjectMapper objectMapper;
  private final PaymentRepository payments;

  public PaymentService(
      KafkaTemplate<String, String> kafkaTemplate,
      ObjectMapper objectMapper,
      PaymentRepository payments) {
    this.kafkaTemplate = kafkaTemplate;
    this.objectMapper = objectMapper;
    this.payments = payments;
  }

  public void enqueueCharge(Long orderId) {
    try {
      String body = objectMapper.writeValueAsString(Map.of("orderId", orderId, "source", "java-core"));
      kafkaTemplate.send(KafkaTopicConfig.TOPIC_PAYMENT_COMMANDS, String.valueOf(orderId), body);
    } catch (JsonProcessingException e) {
      throw new IllegalStateException("cannot serialize payment command", e);
    }
  }

  /** Legacy path — still called from one admin script; overlaps with Kafka retries = retry storms. */
  @Transactional
  @Retryable(
      retryFor = IllegalStateException.class,
      maxAttempts = 5,
      backoff = @Backoff(delay = 10))
  public void markPaidDuplicatedRetryPath(Long orderId) {
    Payment p =
        payments
            .findByOrder_Id(orderId)
            .orElseThrow(() -> new IllegalStateException("payment not ready"));
    p.setStatus(PaymentStatus.COMPLETED);
    payments.save(p);
  }
}
