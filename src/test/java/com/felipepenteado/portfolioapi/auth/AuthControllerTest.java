package com.felipepenteado.portfolioapi.auth;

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
import com.felipepenteado.portfolioapi.security.ApiKeyAuthFilter;
import com.felipepenteado.portfolioapi.security.JsonAccessDeniedHandler;
import com.felipepenteado.portfolioapi.security.JsonAuthenticationEntryPoint;
import com.felipepenteado.portfolioapi.security.JwtAuthFilter;
import com.felipepenteado.portfolioapi.security.JwtService;
import com.felipepenteado.portfolioapi.security.RateLimiterService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = AuthController.class)
@Import({SecurityConfig.class, CorsConfig.class, ApiKeyAuthFilter.class, JwtAuthFilter.class,
        JsonAuthenticationEntryPoint.class, JsonAccessDeniedHandler.class, JwtService.class,
        RateLimiterService.class, AuthService.class})
@EnableConfigurationProperties({JwtProperties.class, AdminProperties.class,
        RateLimitProperties.class, CorsProperties.class})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ApiKeyService apiKeyService;

    @Test
    void loginWithValidCredentialsReturnsAToken() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("admin", "admin-password"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void loginWithWrongPasswordReturns401() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("admin", "wrong-password"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void loginWithUnknownUsernameReturns401() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("nobody", "admin-password"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginWithBlankUsernameReturns400() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"\",\"password\":\"admin-password\"}"))
                .andExpect(status().isBadRequest());
    }
}
