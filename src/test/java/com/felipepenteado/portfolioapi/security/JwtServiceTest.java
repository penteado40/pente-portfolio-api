package com.felipepenteado.portfolioapi.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.felipepenteado.portfolioapi.config.JwtProperties;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private static final String SECRET = "test-secret-key-that-is-at-least-32-bytes-long";

    @Test
    void generatesAndValidatesATokenRoundTrip() {
        JwtService jwtService = new JwtService(new JwtProperties(SECRET, 60_000));

        String token = jwtService.generateToken("admin");

        assertThat(jwtService.validateToken(token)).isTrue();
        assertThat(jwtService.extractUsername(token)).isEqualTo("admin");
    }

    @Test
    void rejectsAnExpiredToken() {
        JwtService jwtService = new JwtService(new JwtProperties(SECRET, -1_000));

        String expiredToken = jwtService.generateToken("admin");

        assertThat(jwtService.validateToken(expiredToken)).isFalse();
    }

    @Test
    void rejectsATokenSignedWithADifferentSecret() {
        JwtService issuer = new JwtService(new JwtProperties(SECRET, 60_000));
        JwtService verifier = new JwtService(new JwtProperties("a-completely-different-secret-key-value!!", 60_000));

        String token = issuer.generateToken("admin");

        assertThat(verifier.validateToken(token)).isFalse();
    }

    @Test
    void rejectsAMalformedToken() {
        JwtService jwtService = new JwtService(new JwtProperties(SECRET, 60_000));

        assertThat(jwtService.validateToken("not-a-real-jwt")).isFalse();
    }
}
