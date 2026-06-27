package com.example.auth_server_2606.jwt;

import com.example.auth_server_2606.jwt.exception.InvalidTokenSignatureException;
import com.example.auth_server_2606.jwt.exception.InvalidTokenFormException;
import com.example.auth_server_2606.jwt.exception.ExpiredTokenException;
import com.example.auth_server_2606.auth.domain.identity.IdentityRole;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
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

    public String createAccessToken(Long identityId, IdentityRole role, Instant now) {
        Instant expiredAt = now.plusSeconds(jwtProperties.getAccessTokenExpirationInSeconds());

        return Jwts.builder()
                .subject(identityId.toString())
                .claim("role", role)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiredAt))
                .signWith(secretKey)
                .compact();
    }

    public Claims extractPayloadBy(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (MalformedJwtException ex) {
            throw new InvalidTokenFormException(ex);
        } catch (SignatureException ex) {
            throw new InvalidTokenSignatureException(ex);
        } catch (ExpiredJwtException ex) {
            throw new ExpiredTokenException(ex);
        }
    }
}
