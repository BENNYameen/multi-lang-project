package com.enterprise.core.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "java-core")
public record GatewayProperties(String gatewayBaseUrl) {}
