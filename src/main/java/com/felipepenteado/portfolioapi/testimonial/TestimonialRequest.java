package com.felipepenteado.portfolioapi.testimonial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TestimonialRequest(
        @NotBlank(message = "must not be blank") @Size(max = 100, message = "must be at most 100 characters") String author,

        @NotBlank(message = "must not be blank") @Size(max = 100, message = "must be at most 100 characters") String roleOrCompany,

        @NotBlank(message = "must not be blank") @Size(max = 2000, message = "must be at most 2000 characters") String message) {
}
