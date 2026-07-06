package com.felipepenteado.portfolioapi.security;

import com.felipepenteado.portfolioapi.config.ApiKeyProperties;
import com.felipepenteado.portfolioapi.exception.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class ApiKeyAuthFilter extends OncePerRequestFilter {

    private static final String API_KEY_HEADER = "X-API-Key";

    private final ApiKeyProperties apiKeyProperties;
    private final RateLimiterService rateLimiterService;
    private final ObjectMapper objectMapper;

    public ApiKeyAuthFilter(ApiKeyProperties apiKeyProperties, RateLimiterService rateLimiterService,
            ObjectMapper objectMapper) {
        this.apiKeyProperties = apiKeyProperties;
        this.rateLimiterService = rateLimiterService;
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        if (!isSubmissionEndpoint(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        if (!rateLimiterService.tryConsume(request.getRemoteAddr())) {
            writeError(response, HttpStatus.TOO_MANY_REQUESTS, "Too many requests",
                    "Rate limit exceeded, please try again later");
            return;
        }

        String providedKey = request.getHeader(API_KEY_HEADER);
        if (!isValidApiKey(providedKey)) {
            writeError(response, HttpStatus.UNAUTHORIZED, "Unauthorized", "Missing or invalid API key");
            return;
        }

        Authentication authentication = new PreAuthenticatedAuthenticationToken("frontend", null,
                List.of(new SimpleGrantedAuthority("ROLE_API_CLIENT")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        filterChain.doFilter(request, response);
    }

    private boolean isSubmissionEndpoint(HttpServletRequest request) {
        String path = request.getRequestURI();
        return "POST".equals(request.getMethod()) && ("/contacts".equals(path) || "/testimonials".equals(path));
    }

    private boolean isValidApiKey(String providedKey) {
        if (providedKey == null) {
            return false;
        }
        byte[] provided = providedKey.getBytes(StandardCharsets.UTF_8);
        byte[] expected = apiKeyProperties.value().getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(provided, expected);
    }

    private void writeError(HttpServletResponse response, HttpStatus status, String error, String message)
            throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(), new ErrorResponse(status.value(), error, message));
    }
}
