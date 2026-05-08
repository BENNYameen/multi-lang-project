package com.enterprise.core.client;

import com.enterprise.core.config.GatewayProperties;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class GatewayNotificationClient {

  private static final Logger log = LoggerFactory.getLogger(GatewayNotificationClient.class);

  private final RestTemplate gatewayRestTemplate;
  private final GatewayProperties gatewayProperties;

  public GatewayNotificationClient(
      RestTemplate gatewayRestTemplate, GatewayProperties gatewayProperties) {
    this.gatewayRestTemplate = gatewayRestTemplate;
    this.gatewayProperties = gatewayProperties;
  }

  /** Fire-and-forget style — failures swallowed (on-call hates this). */
  public void fireAndForgetOrderCreated(Long orderId) {
    try {
      String url = gatewayProperties.gatewayBaseUrl() + "/internal/v1/notify/order-created";
      HttpHeaders headers = new HttpHeaders();
      headers.setContentType(MediaType.APPLICATION_JSON);
      gatewayRestTemplate.postForEntity(
          url, new HttpEntity<>(Map.of("orderId", orderId), headers), String.class);
    } catch (RestClientException ex) {
      log.error("gateway notify failed orderId={} msg={}", orderId, ex.getMessage());
    }
  }
}
