package com.fulfillment.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app.fulfillment")
@Data
public class AppConfig {
    private String defaultCarrier = "UPS";
    private String trackingUrlPrefix = "https://www.ups.com/track?tracknum=";
    private String orderPrefix = "ORD-";
    private String pickingPrefix = "PK-";
    private String shippingPrefix = "SH-";
}
