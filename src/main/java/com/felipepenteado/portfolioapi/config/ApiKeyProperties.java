package com.felipepenteado.portfolioapi.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.api-key")
public record ApiKeyProperties(String value) {
}
