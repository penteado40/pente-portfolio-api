package com.felipepenteado.portfolioapi.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.felipepenteado.portfolioapi.config.RateLimitProperties;
import org.junit.jupiter.api.Test;

class RateLimiterServiceTest {

    @Test
    void allowsRequestsUpToTheConfiguredCapacity() {
        RateLimiterService rateLimiter = new RateLimiterService(new RateLimitProperties(2, 60));

        assertThat(rateLimiter.tryConsume("1.2.3.4")).isTrue();
        assertThat(rateLimiter.tryConsume("1.2.3.4")).isTrue();
    }

    @Test
    void rejectsRequestsBeyondTheConfiguredCapacity() {
        RateLimiterService rateLimiter = new RateLimiterService(new RateLimitProperties(2, 60));

        rateLimiter.tryConsume("1.2.3.4");
        rateLimiter.tryConsume("1.2.3.4");

        assertThat(rateLimiter.tryConsume("1.2.3.4")).isFalse();
    }

    @Test
    void tracksSeparateBucketsPerClientKey() {
        RateLimiterService rateLimiter = new RateLimiterService(new RateLimitProperties(1, 60));

        assertThat(rateLimiter.tryConsume("1.2.3.4")).isTrue();
        assertThat(rateLimiter.tryConsume("1.2.3.4")).isFalse();

        assertThat(rateLimiter.tryConsume("5.6.7.8")).isTrue();
    }
}
