package com.example.supportticketapi.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({
        JwtProperties.class,
        StorageProperties.class,
        SlaProperties.class
})
public class ApplicationPropertiesConfig {
}
