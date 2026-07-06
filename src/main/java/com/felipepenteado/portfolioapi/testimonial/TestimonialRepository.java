package com.felipepenteado.portfolioapi.testimonial;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TestimonialRepository extends JpaRepository<Testimonial, Long> {

    List<Testimonial> findAllByOrderByCreatedAtDesc();

    List<Testimonial> findAllByApprovedOrderByCreatedAtDesc(boolean approved);
}
