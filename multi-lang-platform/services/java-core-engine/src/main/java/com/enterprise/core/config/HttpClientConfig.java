package com.enterprise.core.config;

import com.enterprise.core.common.CorrelationIdHolder;
import com.enterprise.core.common.CorrelationIds;
import java.time.Duration;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.web.client.RestTemplate;

@Configuration
public class HttpClientConfig {

  @Bean
  public RestTemplate gatewayRestTemplate(RestTemplateBuilder builder) {
    ClientHttpRequestInterceptor correlation =
        (req, body, exec) -> {
          String c = CorrelationIdHolder.get();
          if (c != null) {
            req.getHeaders().add(CorrelationIds.HEADER, c);
          }
          return exec.execute(req, body);
        };
    return builder
        .setConnectTimeout(Duration.ofMillis(800))
        .setReadTimeout(Duration.ofMillis(2000))
        .additionalInterceptors(correlation)
        .build();
  }
}
