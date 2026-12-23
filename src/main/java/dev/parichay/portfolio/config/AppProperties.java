package dev.parichay.portfolio.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
        String contactTo,
        CorsProperties cors,
        RateLimitProperties rateLimit,
        MailProperties mail
) {
    public record CorsProperties(List<String> allowedOrigins) {}

    public record RateLimitProperties(int maxRequests, long windowSeconds) {}

    public record MailProperties(
            String provider,
            String from,
            String httpEndpoint,
            String apiKey
    ) {}
}
