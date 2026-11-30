package com.project.home_system.config;

import lombok.Data;
import org.springframework.stereotype.Component;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data 
@Component
@ConfigurationProperties(prefix = "app.monitoring")
public class MonitoringProperties {

    private boolean enabled = true;

    private long intervalMs = 30000;

    private long initialDelayMs = 2000;

    private int connectTimeoutMs = 2000;

    private int readTimeoutMs = 3000;
}