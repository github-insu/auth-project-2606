package com.example.auth_server_2606.jwt;

import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "jwt")
@Getter
public class JwtProperties {
   private final Long accessTokenExpirationInSeconds;
   private final String secretKey;
   private final Long refreshTokenExpirationInSeconds;

   public JwtProperties(Long accessTokenExpirationInSeconds, String secretKey, Long refreshTokenExpirationInSeconds){
       validateExpiration(accessTokenExpirationInSeconds, refreshTokenExpirationInSeconds);
       validateSecretKey(secretKey);
       this.accessTokenExpirationInSeconds = accessTokenExpirationInSeconds;
       this.secretKey = secretKey;
       this.refreshTokenExpirationInSeconds = refreshTokenExpirationInSeconds;
   }

   public void validateExpiration(Long accessTokenExpirationInSeconds, Long refreshTokenExpirationInSeconds) {
       if (accessTokenExpirationInSeconds == null && refreshTokenExpirationInSeconds == null) {
           throw new IllegalArgumentException("Token의 만료 기간 입력은 필수입니다.");
       }
       if (accessTokenExpirationInSeconds < 0 && refreshTokenExpirationInSeconds < 0) {
           throw new IllegalArgumentException("Token의 만료 기간은 음수 일 수 없습니다.");
       }
   }

   public void validateSecretKey(String secretKey) {
       if (secretKey == null || secretKey.isBlank()) {
           throw new IllegalArgumentException("JWT 서명에 필요한 Key 값 입력은 필수입니다.");
       }
   }
}
