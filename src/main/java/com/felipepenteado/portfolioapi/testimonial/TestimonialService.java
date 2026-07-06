package com.felipepenteado.portfolioapi.testimonial;

import com.felipepenteado.portfolioapi.exception.NotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TestimonialService {

    private final TestimonialRepository testimonialRepository;

    public TestimonialService(TestimonialRepository testimonialRepository) {
        this.testimonialRepository = testimonialRepository;
    }

    public TestimonialResponse submit(TestimonialRequest request) {
        Testimonial testimonial = new Testimonial();
        testimonial.setAuthor(request.author());
        testimonial.setRoleOrCompany(request.roleOrCompany());
        testimonial.setMessage(request.message());
        return TestimonialResponse.from(testimonialRepository.save(testimonial));
    }

    public List<TestimonialResponse> listAll(Boolean approved) {
        List<Testimonial> testimonials = approved == null
                ? testimonialRepository.findAllByOrderByCreatedAtDesc()
                : testimonialRepository.findAllByApprovedOrderByCreatedAtDesc(approved);
        return testimonials.stream().map(TestimonialResponse::from).toList();
    }

    public TestimonialResponse getById(Long id) {
        return TestimonialResponse.from(findOrThrow(id));
    }

    public TestimonialResponse approve(Long id) {
        Testimonial testimonial = findOrThrow(id);
        testimonial.setApproved(true);
        return TestimonialResponse.from(testimonialRepository.save(testimonial));
    }

    public void delete(Long id) {
        testimonialRepository.delete(findOrThrow(id));
    }

    private Testimonial findOrThrow(Long id) {
        return testimonialRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("No testimonial with id " + id));
    }
}
