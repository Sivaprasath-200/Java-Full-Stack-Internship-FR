package com.supplychain.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app.supplychain")
@Getter
@Setter
public class AppConfig {
    private int forecastWindow = 30;
    private int kpiRefreshInterval = 60;
    private String currency = "$";
}
