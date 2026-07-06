package com.felipepenteado.portfolioapi.testimonial;

import java.time.Instant;

public record TestimonialResponse(
        Long id,
        String author,
        String roleOrCompany,
        String message,
        boolean approved,
        Instant createdAt,
        Instant updatedAt) {

    public static TestimonialResponse from(Testimonial testimonial) {
        return new TestimonialResponse(
                testimonial.getId(),
                testimonial.getAuthor(),
                testimonial.getRoleOrCompany(),
                testimonial.getMessage(),
                testimonial.isApproved(),
                testimonial.getCreatedAt(),
                testimonial.getUpdatedAt());
    }
}
