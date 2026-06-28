package com.example.auth_server_2606.auth.controller;

import com.example.auth_server_2606.auth.controller.dto.RefreshResponse;
import com.example.auth_server_2606.auth.controller.dto.RegistryRequest;
import com.example.auth_server_2606.auth.controller.dto.RegistryResponse;
import com.example.auth_server_2606.auth.controller.dto.SignInRequest;
import com.example.auth_server_2606.auth.controller.dto.SignInResponse;
import com.example.auth_server_2606.auth.mapper.IdentityMapper;
import com.example.auth_server_2606.auth.service.AuthService;
import com.example.auth_server_2606.auth.service.dto.RefreshResult;
import com.example.auth_server_2606.auth.service.dto.RegistryResult;
import com.example.auth_server_2606.auth.service.dto.SignInResult;
import com.example.auth_server_2606.jwt.JwtProperties;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class AuthController {

    private final AuthService authService;
    private final IdentityMapper identityMapper;
    private final JwtProperties jwtProperties;

    @PostMapping("/identities")
    public RegistryResponse registry(@RequestBody @Valid RegistryRequest request) {
        RegistryResult result = authService.registry(request);

        return identityMapper.toRegistryResponse(result);
    }

    @PostMapping("/auth/sign-in")
    public ResponseEntity<SignInResponse> signIn(@RequestBody @Valid SignInRequest request) {
        SignInResult result = authService.signIn(request);

        ResponseCookie refreshTokenCookieHeader = buildRefreshCookieHeader(result.refreshToken());

        SignInResponse body = identityMapper.toSignInResponse(result.accessToken());

        return ResponseEntity.status(HttpStatus.CREATED)
                .header(HttpHeaders.SET_COOKIE, refreshTokenCookieHeader.toString())
                .body(body);
    }

    @PostMapping("/auth/sign-out")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void signOut(@AuthenticationPrincipal Long identityId,
                        @CookieValue("refreshToken") String refreshToken) {

        authService.signOut(identityId, refreshToken);
    }

    @DeleteMapping("/auth/secession")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void secession(@AuthenticationPrincipal Long identityId,
                          @CookieValue("refreshToken") String refreshToken) {
        authService.secession(identityId, refreshToken);
    }

    @PostMapping("/auth/refresh")
    public ResponseEntity<RefreshResponse> refresh(@CookieValue("refreshToken") String refreshToken) {

        RefreshResult result = authService.refresh(refreshToken);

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
