package com.github.not.n0w.islab2.service.impl;

import com.github.not.n0w.islab2.model.dto.AuthResponse;
import com.github.not.n0w.islab2.model.user.UserEntity;
import com.github.not.n0w.islab2.repository.UserRepository;
import com.github.not.n0w.islab2.service.JwtService;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtServiceImpl implements JwtService {
    private final UserRepository userRepository;
    private final SecretKey secretKey;
    private final int accessTtlSec;
    private final int refreshTtlSec;

    public JwtServiceImpl(@Value("${security.jwt.secret.key}") String secret,
                          @Value("${security.jwt.expiration.sec}") int accessTtlSec,
                          @Value("${security.jwt.expiration.refresh.sec}") int refreshTtlSec, UserRepository userRepository) {
        this.userRepository = userRepository;
        this.secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.accessTtlSec = accessTtlSec;
        this.refreshTtlSec = refreshTtlSec;
    }

    @Override
    public AuthResponse generateTokens(UserEntity user) {
        return new AuthResponse(generateAccessToken(user), generateToken(user, "refresh", refreshTtlSec));
    }

    @Override
    public String generateAccessToken(UserEntity user) {
        return generateToken(user, "access", accessTtlSec);
    }

    private String generateToken(UserEntity user, String type, int ttlSeconds) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(user.getUsername())
                .claim("uid", user.getId())
                .issuedAt(Date.from(now))
                .claim("type", type)
                .expiration(Date.from(now.plusSeconds(ttlSeconds)))
                .signWith(secretKey)
                .compact();
    }

    @Override
    public UserEntity validateToken(String token, String type) {
        var claims = Jwts.parser().verifyWith(secretKey).require("type", type)
                .build().parseSignedClaims(token).getPayload();
        Integer id = claims.get("uid", Integer.class);
        if (id == null) throw new JwtException("Missing user ID");
        return userRepository.findById(id)
                .filter(user -> user.getUsername().equals(claims.getSubject()))
                .orElseThrow(() -> new JwtException("Invalid token user"));
    }
}
