package com.reliaquest.api.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "employee.api")
public class EmployeeApiProperties {

    private String baseUrl;
    private Retry retry = new Retry();
    private Timeout timeout = new Timeout();

    @Data
    public static class Retry {
        private int maxAttempts = 10;
        private long initialDelay = 10000;   // 10 seconds
        private double multiplier = 2.0;
        private long maxDelay = 120000;      // 2 minutes max between retries
    }

    @Data
    public static class Timeout {
        private int connect = 5000;
        private int read = 10000;
    }
}
