package com.felipepenteado.portfolioapi.apikey;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.felipepenteado.portfolioapi.config.AdminProperties;
import com.felipepenteado.portfolioapi.config.CorsConfig;
import com.felipepenteado.portfolioapi.config.CorsProperties;
import com.felipepenteado.portfolioapi.config.JwtProperties;
import com.felipepenteado.portfolioapi.config.RateLimitProperties;
import com.felipepenteado.portfolioapi.config.SecurityConfig;
import com.felipepenteado.portfolioapi.exception.DuplicateApiKeyLabelException;
import com.felipepenteado.portfolioapi.exception.NotFoundException;
import com.felipepenteado.portfolioapi.security.ApiKeyAuthFilter;
import com.felipepenteado.portfolioapi.security.JsonAccessDeniedHandler;
import com.felipepenteado.portfolioapi.security.JsonAuthenticationEntryPoint;
import com.felipepenteado.portfolioapi.security.JwtAuthFilter;
import com.felipepenteado.portfolioapi.security.JwtService;
import com.felipepenteado.portfolioapi.security.RateLimiterService;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = ApiKeyController.class)
@Import({SecurityConfig.class, CorsConfig.class, ApiKeyAuthFilter.class, JwtAuthFilter.class,
        JsonAuthenticationEntryPoint.class, JsonAccessDeniedHandler.class, JwtService.class,
        RateLimiterService.class})
@EnableConfigurationProperties({JwtProperties.class, AdminProperties.class, RateLimitProperties.class,
        CorsProperties.class})
class ApiKeyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private ApiKeyService apiKeyService;

    private String adminToken() {
        return "Bearer " + jwtService.generateToken("admin");
    }

    @Test
    void createWithValidJwtReturns201() throws Exception {
        ApiKeyCreatedResponse response = new ApiKeyCreatedResponse(1L, "frontend", "raw-key-value", Instant.now());
        given(apiKeyService.create(any())).willReturn(response);

        mockMvc.perform(post("/api-keys")
                        .header("Authorization", adminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ApiKeyRequest("frontend"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.value").value("raw-key-value"));
    }

    @Test
    void createWithoutJwtReturns401() throws Exception {
        mockMvc.perform(post("/api-keys")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ApiKeyRequest("frontend"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createWithBlankLabelReturns400() throws Exception {
        mockMvc.perform(post("/api-keys")
                        .header("Authorization", adminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"label\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createWithDuplicateLabelReturns409() throws Exception {
        given(apiKeyService.create(any()))
                .willThrow(new DuplicateApiKeyLabelException("An API key with label 'frontend' already exists"));

        mockMvc.perform(post("/api-keys")
                        .header("Authorization", adminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ApiKeyRequest("frontend"))))
                .andExpect(status().isConflict());
    }

    @Test
    void listAllWithValidJwtReturns200() throws Exception {
        given(apiKeyService.listAll())
                .willReturn(List.of(new ApiKeyResponse(1L, "frontend", false, Instant.now())));

        mockMvc.perform(get("/api-keys").header("Authorization", adminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].label").value("frontend"));
    }

    @Test
    void listAllWithoutJwtReturns401() throws Exception {
        mockMvc.perform(get("/api-keys")).andExpect(status().isUnauthorized());
    }

    @Test
    void revokeWithValidJwtReturns204() throws Exception {
        mockMvc.perform(delete("/api-keys/1").header("Authorization", adminToken()))
                .andExpect(status().isNoContent());

        verify(apiKeyService).revoke(eq(1L));
    }

    @Test
    void revokeUnknownIdReturns404() throws Exception {
        doThrow(new NotFoundException("No API key with id 99")).when(apiKeyService).revoke(99L);

        mockMvc.perform(delete("/api-keys/99").header("Authorization", adminToken()))
                .andExpect(status().isNotFound());
    }
}
