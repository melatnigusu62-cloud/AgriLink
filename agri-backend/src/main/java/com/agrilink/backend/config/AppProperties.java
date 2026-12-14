package com.agrilink.backend.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "agrilink")
public record AppProperties(
        Jwt jwt,
        Cors cors,
        Storage storage,
        Seed seed
) {
    public record Jwt(String secret, long expirationMinutes) {}
    public record Cors(List<String> allowedOrigins) {}
    public record Storage(String root) {}
    public record Seed(String adminEmail, String adminPassword) {}
}
