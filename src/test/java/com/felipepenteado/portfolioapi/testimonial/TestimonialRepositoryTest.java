package com.felipepenteado.portfolioapi.testimonial;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class TestimonialRepositoryTest {

    @Autowired
    private TestimonialRepository testimonialRepository;

    @Test
    void findsAllTestimonialsOrderedByCreatedAtDescending() throws InterruptedException {
        testimonialRepository.save(newTestimonial("Alice", "CTO at Acme", "First"));
        Thread.sleep(5);
        testimonialRepository.save(newTestimonial("Bob", "CEO at Beta", "Second"));

        List<Testimonial> result = testimonialRepository.findAllByOrderByCreatedAtDesc();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getAuthor()).isEqualTo("Bob");
        assertThat(result.get(1).getAuthor()).isEqualTo("Alice");
    }

    @Test
    void filtersTestimonialsByApprovedState() {
        Testimonial approved = newTestimonial("Alice", "CTO at Acme", "First");
        approved.setApproved(true);
        testimonialRepository.save(approved);
        testimonialRepository.save(newTestimonial("Bob", "CEO at Beta", "Second"));

        List<Testimonial> approvedOnly = testimonialRepository.findAllByApprovedOrderByCreatedAtDesc(true);
        List<Testimonial> pendingOnly = testimonialRepository.findAllByApprovedOrderByCreatedAtDesc(false);

        assertThat(approvedOnly).extracting(Testimonial::getAuthor).containsExactly("Alice");
        assertThat(pendingOnly).extracting(Testimonial::getAuthor).containsExactly("Bob");
    }

    @Test
    void defaultsToNotApprovedOnCreation() {
        Testimonial saved = testimonialRepository.save(newTestimonial("Jane", "CTO at Acme", "Hello"));

        assertThat(saved.isApproved()).isFalse();
        assertThat(saved.getCreatedAt()).isNotNull();
    }

    private Testimonial newTestimonial(String author, String roleOrCompany, String message) {
        Testimonial testimonial = new Testimonial();
        testimonial.setAuthor(author);
        testimonial.setRoleOrCompany(roleOrCompany);
        testimonial.setMessage(message);
        return testimonial;
    }
}
