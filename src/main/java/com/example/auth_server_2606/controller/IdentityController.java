package com.example.auth_server_2606.controller;

import com.example.auth_server_2606.controller.dto.RefreshResponse;
import com.example.auth_server_2606.controller.dto.RegistryIdentityRequest;
import com.example.auth_server_2606.controller.dto.RegistryIdentityResponse;
import com.example.auth_server_2606.controller.dto.SignInRequest;
import com.example.auth_server_2606.controller.dto.SignInResponse;
import com.example.auth_server_2606.jwt.JwtProperties;
import com.example.auth_server_2606.mapper.IdentityMapper;
import com.example.auth_server_2606.service.IdentityService;
import com.example.auth_server_2606.service.dto.RefreshResult;
import com.example.auth_server_2606.service.dto.SignInResult;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class IdentityController {

    private final IdentityService identityService;
    private final IdentityMapper identityMapper;
    private final JwtProperties jwtProperties;

    @PostMapping("/identities")
    public RegistryIdentityResponse registry(@RequestBody @Valid RegistryIdentityRequest request) {
        return identityService.registry(request);
    }

    @PostMapping("/auth/sign-in")
    public ResponseEntity<SignInResponse> signIn(@RequestBody @Valid SignInRequest request) {
        SignInResult result = identityService.signIn(request);

        ResponseCookie refreshTokenCookieHeader = buildRefreshCookieHeader(result.refreshToken());

        SignInResponse body = identityMapper.toSignInResponse(result.accessToken());

        return ResponseEntity.status(HttpStatus.CREATED)
                .header(HttpHeaders.SET_COOKIE, refreshTokenCookieHeader.toString())
                .body(body);
    }

    @PostMapping("/auth/sign-out")
    public ResponseEntity<Void> signOut(@CookieValue("refreshToken") String refreshToken) {
        identityService.signOut(refreshToken);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/auth/refresh")
    public ResponseEntity<RefreshResponse> refresh(@CookieValue("refreshToken") String refreshToken) {

        RefreshResult result = identityService.refresh(refreshToken);

        ResponseCookie refreshTokenCookieHeader = buildRefreshCookieHeader(result.newRefreshToken());

        RefreshResponse body = identityMapper.toRefreshResponse(result.newAccessToken());

        return ResponseEntity.status(HttpStatus.CREATED)
                .header(HttpHeaders.SET_COOKIE, refreshTokenCookieHeader.toString())
                .body(body);
    }

    private ResponseCookie buildRefreshCookieHeader(String refreshToken) {
        return ResponseCookie.from("refreshToken", refreshToken)
                .httpOnly(true)
                .secure(false) // 현재 HTTP로 통신하므로 false 설정
                .path("/")
                .maxAge(jwtProperties.getRefreshTokenExpirationInSeconds())
                .sameSite("Lax")
                .build();
    }
}
