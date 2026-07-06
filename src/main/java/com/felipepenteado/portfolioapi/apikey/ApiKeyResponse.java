package com.felipepenteado.portfolioapi.apikey;

import java.time.Instant;

public record ApiKeyResponse(Long id, String label, boolean revoked, Instant createdAt) {

    public static ApiKeyResponse from(ApiKey apiKey) {
        return new ApiKeyResponse(apiKey.getId(), apiKey.getLabel(), apiKey.isRevoked(), apiKey.getCreatedAt());
    }
}
