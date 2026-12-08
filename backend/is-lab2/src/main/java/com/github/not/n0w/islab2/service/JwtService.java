package com.github.not.n0w.islab2.service;

import com.github.not.n0w.islab2.model.dto.AuthResponse;
import com.github.not.n0w.islab2.model.user.UserEntity;

public interface JwtService {
    String generateAccessToken(UserEntity user);
    AuthResponse generateTokens(UserEntity user);
    UserEntity validateToken(String jwt, String type);
}
