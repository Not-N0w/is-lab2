package com.github.not.n0w.islab2.service;

import com.github.not.n0w.islab2.model.dto.AuthResponse;

public interface AuthService {
    AuthResponse authenticate(String username, String password);
    String refreshToken(String refreshToken);
}
