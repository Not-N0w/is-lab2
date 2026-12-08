package com.github.not.n0w.islab2.controller;

import com.github.not.n0w.islab2.model.dto.AuthRequest;
import com.github.not.n0w.islab2.model.dto.AuthResponse;
import com.github.not.n0w.islab2.model.dto.RefreshRequest;
import com.github.not.n0w.islab2.model.user.Role;
import com.github.not.n0w.islab2.model.user.UserEntity;
import com.github.not.n0w.islab2.service.AuthService;
import com.github.not.n0w.islab2.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final UserService userService;

    @PostMapping("/public/login")
    public AuthResponse login(@Valid @RequestBody AuthRequest req) {
        return authService.authenticate(req.getUsername(), req.getPassword());
    }

    @PostMapping("/public/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody AuthRequest req) {
        userService.addUser(req.getUsername(), req.getPassword());
        return authService.authenticate(req.getUsername(), req.getPassword());
    }

    @PostMapping("/public/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest req) {
        return new AuthResponse(authService.refreshToken(req.getRefreshToken()), req.getRefreshToken());
    }

    @GetMapping("/name")
    public String getUsername(Principal principal) {
        return principal.getName();
    }

    @GetMapping("/role")
    public String getRole(Principal principal) {
        UserEntity user = userService.getUserByUsername(principal.getName());
        return user.getRoles().contains(Role.ROLE_ADMIN) ? "ADMIN" : "USER";
    }
}