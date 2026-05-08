package com.enterprise.core.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

  public static final String TOPIC_ORDERS_CREATED = "orders.created";
  public static final String TOPIC_INVENTORY_ADJUST = "inventory.adjust";
  public static final String TOPIC_PAYMENT_COMMANDS = "payment.commands";
  public static final String TOPIC_DLQ_PAYMENT = "payment.commands.dlq";

  @Bean
  public NewTopic ordersCreated() {
    return TopicBuilder.name(TOPIC_ORDERS_CREATED).partitions(3).replicas(1).build();
  }

  @Bean
  public NewTopic inventoryAdjust() {
    return TopicBuilder.name(TOPIC_INVENTORY_ADJUST).partitions(3).replicas(1).build();
  }

  @Bean
  public NewTopic paymentCommands() {
    return TopicBuilder.name(TOPIC_PAYMENT_COMMANDS).partitions(3).replicas(1).build();
  }

  @Bean
  public NewTopic paymentDlq() {
    return TopicBuilder.name(TOPIC_DLQ_PAYMENT).partitions(1).replicas(1).build();
  }
}
