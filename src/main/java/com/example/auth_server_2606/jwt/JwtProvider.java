package com.example.auth_server_2606.jwt;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Component
public class JwtProvider {

    private JwtProperties jwtProperties;
    private SecretKey secretKey;

    private JwtProvider(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
        this.secretKey = Keys.hmacShaKeyFor(jwtProperties.getSecretKey().getBytes(StandardCharsets.UTF_8));
    }

    // 책임: 생성, 검증, 파싱

    public String createAccessToken(Long identityId, Instant now) {
        Instant expiredAt = now.plusSeconds(jwtProperties.getAccessTokenExpirationInSeconds());

        return Jwts.builder()
                .subject(identityId.toString())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiredAt))
                .signWith(secretKey)
                .compact();
    }

    public void validateAccessToken() {

    }

    public void parseAccessToken() {

    }
}
