package com.felipepenteado.portfolioapi.contact;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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

@WebMvcTest(controllers = ContactController.class)
@Import({SecurityConfig.class, CorsConfig.class, ApiKeyAuthFilter.class, JwtAuthFilter.class,
        JsonAuthenticationEntryPoint.class, JsonAccessDeniedHandler.class, JwtService.class,
        RateLimiterService.class})
@EnableConfigurationProperties({JwtProperties.class, AdminProperties.class,
        RateLimitProperties.class, CorsProperties.class})
class ContactControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private ContactService contactService;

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
        ContactRequest request = new ContactRequest("Jane Doe", "jane@example.com", "Hello there");
        ContactResponse response = new ContactResponse(1L, "Jane Doe", "jane@example.com", "Hello there",
                Instant.now(), null);
        given(contactService.submit(any())).willReturn(response);

        mockMvc.perform(post("/contacts")
                        .header("X-API-Key", "test-api-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Jane Doe"));
    }

    @Test
    void submitWithoutApiKeyReturns401() throws Exception {
        ContactRequest request = new ContactRequest("Jane Doe", "jane@example.com", "Hello there");

        mockMvc.perform(post("/contacts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void submitWithBlankMessageReturns400() throws Exception {
        String invalidBody = """
                {"name":"Jane Doe","email":"jane@example.com","message":""}
                """;

        mockMvc.perform(post("/contacts")
                        .header("X-API-Key", "test-api-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void submitWithInvalidEmailReturns400() throws Exception {
        String invalidBody = """
                {"name":"Jane Doe","email":"not-an-email","message":"Hello"}
                """;

        mockMvc.perform(post("/contacts")
                        .header("X-API-Key", "test-api-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listAllWithoutJwtReturns401() throws Exception {
        mockMvc.perform(get("/contacts"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void listAllWithValidJwtReturns200() throws Exception {
        ContactResponse response = new ContactResponse(1L, "Jane Doe", "jane@example.com", "Hello there",
                Instant.now(), null);
        given(contactService.listAll()).willReturn(List.of(response));

        mockMvc.perform(get("/contacts").header("Authorization", adminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void getByIdWithUnknownIdReturns404() throws Exception {
        given(contactService.getById(99L)).willThrow(new NotFoundException("No contact message with id 99"));

        mockMvc.perform(get("/contacts/99").header("Authorization", adminToken()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void deleteWithValidJwtReturns204() throws Exception {
        mockMvc.perform(delete("/contacts/1").header("Authorization", adminToken()))
                .andExpect(status().isNoContent());

        verify(contactService).delete(eq(1L));
    }

    @Test
    void deleteWithoutJwtReturns401() throws Exception {
        mockMvc.perform(delete("/contacts/1"))
                .andExpect(status().isUnauthorized());
    }
}
