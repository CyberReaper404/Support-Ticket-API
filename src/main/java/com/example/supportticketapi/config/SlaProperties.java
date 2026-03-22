package com.example.supportticketapi.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.sla")
public record SlaProperties(
        long lowHours,
        long mediumHours,
        long highHours,
        long criticalHours
) {
}
