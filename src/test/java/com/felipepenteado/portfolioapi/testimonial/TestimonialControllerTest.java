package com.felipepenteado.portfolioapi.testimonial;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.felipepenteado.portfolioapi.apikey.ApiKeyService;
import com.felipepenteado.portfolioapi.config.AdminProperties;
import com.felipepenteado.portfolioapi.config.CorsConfig;
import com.felipepenteado.portfolioapi.config.CorsProperties;
import com.felipepenteado.portfolioapi.config.JwtProperties;
import com.felipepenteado.portfolioapi.config.RateLimitProperties;
import com.felipepenteado.portfolioapi.config.SecurityConfig;
import com.felipepenteado.portfolioapi.exception.NotFoundException;
import com.felipepenteado.portfolioapi.security.ApiKeyAuthFilter;
import com.felipepenteado.portfolioapi.security.JsonAccessDeniedHandler;
import com.felipepenteado.portfolioapi.security.JsonAuthenticationEntryPoint;
import com.felipepenteado.portfolioapi.security.JwtAuthFilter;
import com.felipepenteado.portfolioapi.security.JwtService;
import com.felipepenteado.portfolioapi.security.RateLimiterService;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = TestimonialController.class)
@Import({SecurityConfig.class, CorsConfig.class, ApiKeyAuthFilter.class, JwtAuthFilter.class,
        JsonAuthenticationEntryPoint.class, JsonAccessDeniedHandler.class, JwtService.class,
        RateLimiterService.class})
@EnableConfigurationProperties({JwtProperties.class, AdminProperties.class,
        RateLimitProperties.class, CorsProperties.class})
class TestimonialControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private TestimonialService testimonialService;

    @MockitoBean
    private ApiKeyService apiKeyService;

    private String adminToken() {
        return "Bearer " + jwtService.generateToken("admin");
    }

    @BeforeEach
    void setUpApiKey() {
        given(apiKeyService.isValid("test-api-key")).willReturn(true);
    }

    @Test
    void submitWithValidApiKeyReturns201() throws Exception {
        TestimonialRequest request = new TestimonialRequest("Jane Doe", "CTO at Acme", "Great to work with");
        TestimonialResponse response = new TestimonialResponse(1L, "Jane Doe", "CTO at Acme", "Great to work with",
                false, Instant.now(), null);
        given(testimonialService.submit(any())).willReturn(response);

        mockMvc.perform(post("/testimonials")
                        .header("X-API-Key", "test-api-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.approved").value(false));
    }

    @Test
    void submitWithoutApiKeyReturns401() throws Exception {
        TestimonialRequest request = new TestimonialRequest("Jane Doe", "CTO at Acme", "Great to work with");

        mockMvc.perform(post("/testimonials")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void submitWithBlankRoleOrCompanyReturns400() throws Exception {
        String invalidBody = """
                {"author":"Jane Doe","roleOrCompany":"","message":"Great to work with"}
                """;

        mockMvc.perform(post("/testimonials")
                        .header("X-API-Key", "test-api-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listAllWithoutJwtReturns401() throws Exception {
        mockMvc.perform(get("/testimonials"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void listAllWithApprovedFilterReturns200() throws Exception {
        TestimonialResponse approved = new TestimonialResponse(2L, "Bob", "CEO at Beta", "Great work", true,
                Instant.now(), Instant.now());
        given(testimonialService.listAll(true)).willReturn(List.of(approved));

        mockMvc.perform(get("/testimonials").param("approved", "true").header("Authorization", adminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].approved").value(true));
    }

    @Test
    void listAllWithoutFilterPassesNull() throws Exception {
        given(testimonialService.listAll(isNull())).willReturn(List.of());

        mockMvc.perform(get("/testimonials").header("Authorization", adminToken()))
                .andExpect(status().isOk());
    }

    @Test
    void approveWithValidJwtReturns200() throws Exception {
        TestimonialResponse approved = new TestimonialResponse(1L, "Jane Doe", "CTO at Acme", "Great to work with",
                true, Instant.now(), Instant.now());
        given(testimonialService.approve(1L)).willReturn(approved);

        mockMvc.perform(patch("/testimonials/1/approve").header("Authorization", adminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.approved").value(true));
    }

    @Test
    void approveWithoutJwtReturns401() throws Exception {
        mockMvc.perform(patch("/testimonials/1/approve"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getByIdWithUnknownIdReturns404() throws Exception {
        given(testimonialService.getById(99L)).willThrow(new NotFoundException("No testimonial with id 99"));

        mockMvc.perform(get("/testimonials/99").header("Authorization", adminToken()))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteWithValidJwtReturns204() throws Exception {
        mockMvc.perform(delete("/testimonials/1").header("Authorization", adminToken()))
                .andExpect(status().isNoContent());

        verify(testimonialService).delete(eq(1L));
    }
}
