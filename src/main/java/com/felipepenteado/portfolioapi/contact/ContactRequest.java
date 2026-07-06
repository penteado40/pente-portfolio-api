package com.felipepenteado.portfolioapi.contact;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ContactRequest(
        @NotBlank(message = "must not be blank") @Size(max = 100, message = "must be at most 100 characters") String name,

        @NotBlank(message = "must not be blank") @Email(message = "must be a valid email address") String email,

        @NotBlank(message = "must not be blank") @Size(max = 2000, message = "must be at most 2000 characters") String message) {
}
