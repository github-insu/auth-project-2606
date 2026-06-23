package com.example.auth_server_2606.repository;

import com.example.auth_server_2606.jwt.JwtProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;

@Repository
@RequiredArgsConstructor
public class ValkeyRepository {

    private static final String PREFIX = "auth:refresh:";
    private final RedisTemplate<String, String> valkeyTemplate;
    private final JwtProperties jwtProperties;

    public void saveRefreshToken(String refreshTokenHash, String identityId) {
        valkeyTemplate.opsForValue().set(
                PREFIX + refreshTokenHash,
                refreshTokenHash,
                Duration.ofSeconds(jwtProperties.getRefreshTokenExpirationInSeconds())
        );
    }

    public String findIdentityId(String refreshTokenHash) {
        return valkeyTemplate.opsForValue().get(
                PREFIX + refreshTokenHash
        );
    }

    public void delete(String refreshTokenHash) {
        valkeyTemplate.delete(PREFIX + refreshTokenHash);
    }
}
