package com.felipepenteado.portfolioapi.auth;

import com.felipepenteado.portfolioapi.config.AdminProperties;
import com.felipepenteado.portfolioapi.exception.InvalidCredentialsException;
import com.felipepenteado.portfolioapi.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AdminProperties adminProperties;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(AdminProperties adminProperties, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.adminProperties = adminProperties;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public String login(String username, String password) {
        boolean usernameMatches = adminProperties.username().equals(username);
        boolean passwordMatches = passwordEncoder.matches(password, adminProperties.passwordHash());

        if (!usernameMatches || !passwordMatches) {
            throw new InvalidCredentialsException("Invalid username or password");
        }

        return jwtService.generateToken(username);
    }
}
