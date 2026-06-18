package com.example.auth_server_2606.jwt;

import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "jwt")
@Getter
public class JwtProperties {
   private final Long accessTokenExpirationInSeconds;
   private final String secretKey;

   public JwtProperties(Long accessTokenExpirationInSeconds, String secretKey){
       validateExpiration(accessTokenExpirationInSeconds);
       validateSecretKey(secretKey);
       this.accessTokenExpirationInSeconds = accessTokenExpirationInSeconds;
       this.secretKey = secretKey;
   }

   public void validateExpiration(Long accessTokenExpirationInSeconds) {
       if (accessTokenExpirationInSeconds == null) {
           throw new IllegalArgumentException("Access Token의 만료 기간 입력은 필수입니다.");
       }
       if (accessTokenExpirationInSeconds < 0) {
           throw new IllegalArgumentException("음수 일 수 없습니다.");
       }
   }

   public void validateSecretKey(String secretKey) {
       if (secretKey == null || secretKey.isBlank()) {
           throw new IllegalArgumentException("JWT 서명에 필요한 Key 값 입력은 필수입니다.");
       }
   }
}
