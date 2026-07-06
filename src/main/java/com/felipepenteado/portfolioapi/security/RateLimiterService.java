package com.felipepenteado.portfolioapi.security;

import com.felipepenteado.portfolioapi.config.RateLimitProperties;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class RateLimiterService {

    private final int capacity;
    private final Duration refillPeriod;
    private final ConcurrentHashMap<String, Bucket> buckets = new ConcurrentHashMap<>();

    public RateLimiterService(RateLimitProperties properties) {
        this.capacity = properties.capacity();
        this.refillPeriod = Duration.ofSeconds(properties.refillPeriodSeconds());
    }

    public boolean tryConsume(String clientKey) {
        return buckets.computeIfAbsent(clientKey, key -> newBucket()).tryConsume(1);
    }

    private Bucket newBucket() {
        Bandwidth limit = Bandwidth.classic(capacity, Refill.greedy(capacity, refillPeriod));
        return Bucket.builder().addLimit(limit).build();
    }
}
