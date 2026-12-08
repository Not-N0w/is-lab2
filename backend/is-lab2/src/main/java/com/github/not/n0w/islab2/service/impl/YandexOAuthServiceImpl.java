package com.github.not.n0w.islab2.service.impl;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.github.not.n0w.islab2.model.dto.AuthResponse;
import com.github.not.n0w.islab2.service.JwtService;
import com.github.not.n0w.islab2.service.UserService;
import com.github.not.n0w.islab2.service.YandexOAuthService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.http.HttpClient;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class YandexOAuthServiceImpl implements YandexOAuthService {
    private record Profile(String id, String login, @JsonProperty("client_id") String clientId) {}
    private record PendingLogin(String state, Instant expiresAt) {}

    private static final String SESSION_KEY = "yandexLogin";
    private final UserService userService;
    private final JwtService jwtService;
    private final RestClient client = createClient();

    @Value("${YANDEX_CLIENT_ID}")
    private String clientId;
    @Value("${YANDEX_REDIRECT_URI}")
    private String redirectUri;

    public YandexOAuthService.LoginConfig start(HttpSession session) {
        String state = UUID.randomUUID().toString();
        session.setAttribute(SESSION_KEY, new PendingLogin(state, Instant.now().plusSeconds(600)));
        return new YandexOAuthService.LoginConfig(clientId, redirectUri, state);
    }

    public AuthResponse exchange(YandexOAuthService.ExchangeRequest request, HttpSession session) {
        consumeState(session, request.state());
        Profile profile = getProfile(request.accessToken());
        return jwtService.generateTokens(userService.findOrCreateYandexUser(profile.id(), profile.login()));
    }

    private void consumeState(HttpSession session, String state) {
        synchronized (session) {
            PendingLogin pending = (PendingLogin) session.getAttribute(SESSION_KEY);
            if (pending == null || !pending.state().equals(state) || pending.expiresAt().isBefore(Instant.now())) {
                throw new BadCredentialsException("Yandex login expired. Please try again");
            }
            session.removeAttribute(SESSION_KEY);
        }
    }

    private Profile getProfile(String token) {
        Profile profile;
        try {
            profile = client.get().uri("https://login.yandex.ru/info?format=json")
                    .header(HttpHeaders.AUTHORIZATION, "OAuth " + token)
                    .retrieve().body(Profile.class);
        } catch (RestClientException e) {
            throw new BadCredentialsException("Could not verify the Yandex login");
        }
        if (profile == null || !clientId.equals(profile.clientId())
                || !StringUtils.hasText(profile.id()) || !StringUtils.hasText(profile.login())) {
            throw new BadCredentialsException("Invalid Yandex profile");
        }
        return profile;
    }

    private static RestClient createClient() {
        var http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        var factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofSeconds(8));
        return RestClient.builder().requestFactory(factory).build();
    }
}
