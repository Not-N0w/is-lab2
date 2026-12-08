package com.github.not.n0w.islab2.service.impl;

import com.github.not.n0w.islab2.model.dto.AuthResponse;
import com.github.not.n0w.islab2.service.AuthService;
import com.github.not.n0w.islab2.service.JwtService;
import com.github.not.n0w.islab2.service.UserService;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final JwtService jwtService;
    private final AuthenticationManager authManager;
    private final UserService userService;

    @Override
    public AuthResponse authenticate(String username, String password) {
        try {
            authManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
        } catch (AuthenticationException e) {
            throw new BadCredentialsException("Wrong username or password");
        }
        return jwtService.generateTokens(userService.getUserByUsername(username));
    }

    @Override
    public String refreshToken(String refreshToken) {
        try {
            return jwtService.generateAccessToken(jwtService.validateToken(refreshToken, "refresh"));
        } catch (JwtException | IllegalArgumentException e) {
            throw new BadCredentialsException("Invalid refresh token", e);
        }
    }
}
