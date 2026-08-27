package com.example.threads.config;

import jakarta.validation.constraints.Min;

@org.springframework.boot.context.properties.ConfigurationProperties(prefix = "app.threads")
@org.springframework.validation.annotation.Validated
public record ThreadPoolProperties(@Min(1) int count) {
}
