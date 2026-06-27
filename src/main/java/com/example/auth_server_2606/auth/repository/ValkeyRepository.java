package com.example.auth_server_2606.auth.repository;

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

    public void saveRefreshToken(String hashedRefreshToken, String identityId) {
        valkeyTemplate.opsForValue().set(
                PREFIX + hashedRefreshToken,
                identityId,
                Duration.ofSeconds(jwtProperties.getRefreshTokenExpirationInSeconds())
        );
    }

    public String findIdentityId(String hashedRefreshToken) {
        return valkeyTemplate.opsForValue().get(
                PREFIX + hashedRefreshToken
        );
    }

    public void delete(String hashedRefreshToken) {
        valkeyTemplate.delete(PREFIX + hashedRefreshToken);
    }
}
