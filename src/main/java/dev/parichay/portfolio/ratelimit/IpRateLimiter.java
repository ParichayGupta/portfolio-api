package dev.parichay.portfolio.ratelimit;

import dev.parichay.portfolio.config.AppProperties;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class IpRateLimiter {

    private final int maxRequests;
    private final long windowSeconds;
    private final Clock clock;
    private final ConcurrentHashMap<String, Deque<Instant>> requestLogs = new ConcurrentHashMap<>();

    @Autowired
    public IpRateLimiter(AppProperties appProperties) {
        this(
                appProperties.rateLimit() != null ? appProperties.rateLimit().maxRequests() : 5,
                appProperties.rateLimit() != null ? appProperties.rateLimit().windowSeconds() : 900,
                Clock.systemUTC()
        );
    }

    public IpRateLimiter(int maxRequests, long windowSeconds, Clock clock) {
        this.maxRequests = Math.max(1, maxRequests);
        this.windowSeconds = Math.max(1, windowSeconds);
        this.clock = clock;
    }

    public boolean tryConsume(String clientIp) {
        String key = (clientIp == null || clientIp.isBlank()) ? "unknown" : clientIp.trim();
        Instant now = clock.instant();
        Instant cutoff = now.minusSeconds(windowSeconds);

        Deque<Instant> timestamps = requestLogs.computeIfAbsent(key, ignored -> new ArrayDeque<>());
        synchronized (timestamps) {
            while (!timestamps.isEmpty() && timestamps.peekFirst().isBefore(cutoff)) {
                timestamps.pollFirst();
            }
            if (timestamps.size() >= maxRequests) {
                return false;
            }
            timestamps.addLast(now);
            return true;
        }
    }

    public long getWindowSeconds() {
        return windowSeconds;
    }
}
