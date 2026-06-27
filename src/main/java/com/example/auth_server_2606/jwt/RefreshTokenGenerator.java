package com.example.auth_server_2606.jwt;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.token.Sha512DigestUtils;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Base64;

@Component
@RequiredArgsConstructor
public final class RefreshTokenGenerator {

    private final SecureRandom secureRandom = new SecureRandom();
    private final Base64.Encoder base64Encoder = Base64.getUrlEncoder().withoutPadding();

    public String generateSecureRandom() {
        byte[] randomBytes = new byte[32]; // 256비트
        secureRandom.nextBytes(randomBytes);

        return base64Encoder.encodeToString(randomBytes);
    }

    public String generateHashedRefreshToken(String refreshToken) {
        return Sha512DigestUtils.shaHex(refreshToken);
    }
}
