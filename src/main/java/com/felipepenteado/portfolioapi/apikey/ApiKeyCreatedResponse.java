package com.felipepenteado.portfolioapi.apikey;

import java.time.Instant;

public record ApiKeyCreatedResponse(Long id, String label, String value, Instant createdAt) {
}
