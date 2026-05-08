package com.enterprise.core.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

  @Bean
  public OpenAPI coreOpenApi() {
    return new OpenAPI()
        .info(
            new Info()
                .title("Java Core Engine")
                .version("v0.9")
                .description("Internal REST + Kafka facade. Some endpoints are gateway-only."));
  }
}
