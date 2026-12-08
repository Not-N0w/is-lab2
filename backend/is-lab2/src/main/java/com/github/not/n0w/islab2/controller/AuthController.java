package com.github.not.n0w.islab2.controller;

import com.github.not.n0w.islab2.model.dto.AuthRequest;
import com.github.not.n0w.islab2.model.dto.AuthResponse;
import com.github.not.n0w.islab2.model.dto.RefreshRequest;
import com.github.not.n0w.islab2.model.user.Role;
import com.github.not.n0w.islab2.model.user.UserEntity;
import com.github.not.n0w.islab2.service.AuthService;
import com.github.not.n0w.islab2.service.UserService;
import com.github.not.n0w.islab2.service.YandexOAuthService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final UserService userService;
    private final YandexOAuthService yandexOAuthService;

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

    @GetMapping("/public/yandex/start")
    public ResponseEntity<YandexOAuthService.LoginConfig> getYandexAuth(HttpSession session) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(yandexOAuthService.start(session));
    }

    @PostMapping("/public/yandex/exchange")
    public ResponseEntity<AuthResponse> exchangeYandexToken(
            @Valid @RequestBody YandexOAuthService.ExchangeRequest body, HttpSession session) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(yandexOAuthService.exchange(body, session));
    }
}
