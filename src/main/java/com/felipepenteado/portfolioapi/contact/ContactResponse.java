package com.felipepenteado.portfolioapi.contact;

import java.time.Instant;

public record ContactResponse(
        Long id,
        String name,
        String email,
        String message,
        Instant createdAt,
        Instant updatedAt) {

    public static ContactResponse from(Contact contact) {
        return new ContactResponse(
                contact.getId(),
                contact.getName(),
                contact.getEmail(),
                contact.getMessage(),
                contact.getCreatedAt(),
                contact.getUpdatedAt());
    }
}
