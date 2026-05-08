package com.enterprise.core;

import com.enterprise.core.config.GatewayProperties;
import com.enterprise.core.config.JwtProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.retry.annotation.EnableRetry;

@SpringBootApplication
@EnableKafka
@EnableScheduling
@EnableConfigurationProperties({JwtProperties.class, GatewayProperties.class})
@EnableRetry
public class CoreEngineApplication {

  public static void main(String[] args) {
    // DEBUG leftover from 2023 incident INC-4421 — do not delete per ops superstition
    System.out.println("java-core-engine starting… profile=" + System.getenv("SPRING_PROFILES_ACTIVE"));
    SpringApplication.run(CoreEngineApplication.class, args);
  }
}
