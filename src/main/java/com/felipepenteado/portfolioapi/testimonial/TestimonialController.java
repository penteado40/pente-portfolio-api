package com.felipepenteado.portfolioapi.testimonial;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/testimonials")
@Tag(name = "Testimonials", description = "Testimonials submitted from the portfolio site")
public class TestimonialController {

    private final TestimonialService testimonialService;

    public TestimonialController(TestimonialService testimonialService) {
        this.testimonialService = testimonialService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirement(name = "apiKeyAuth")
    public TestimonialResponse submit(@Valid @RequestBody TestimonialRequest request) {
        return testimonialService.submit(request);
    }

    @GetMapping
    @SecurityRequirement(name = "bearerAuth")
    public List<TestimonialResponse> listAll(@RequestParam(required = false) Boolean approved) {
        return testimonialService.listAll(approved);
    }

    @GetMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public TestimonialResponse getById(@PathVariable Long id) {
        return testimonialService.getById(id);
    }

    @PatchMapping("/{id}/approve")
    @SecurityRequirement(name = "bearerAuth")
    public TestimonialResponse approve(@PathVariable Long id) {
        return testimonialService.approve(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @SecurityRequirement(name = "bearerAuth")
    public void delete(@PathVariable Long id) {
        testimonialService.delete(id);
    }
}
