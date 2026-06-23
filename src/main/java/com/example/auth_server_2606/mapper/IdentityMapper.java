package com.example.auth_server_2606.mapper;

import com.example.auth_server_2606.controller.dto.RefreshResponse;
import com.example.auth_server_2606.controller.dto.SignInResponse;
import com.example.auth_server_2606.controller.dto.RegistryIdentityResponse;
import com.example.auth_server_2606.service.Identity;
import com.example.auth_server_2606.service.IdentityRole;
import com.example.auth_server_2606.service.dto.RefreshResult;
import com.example.auth_server_2606.service.dto.SignInResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
public class IdentityMapper {

    public Identity createEntity(String email, String encodedPassword, Instant now) {
        return new Identity(
                null,
                email,
                encodedPassword,
                IdentityRole.ROLE_USER,
                now
        );
    }

    public RegistryIdentityResponse toRegistryResponse(Identity identity) {
        return new RegistryIdentityResponse(
                identity.getId(),
                identity.getEmail(),
                identity.getRole(),
                identity.getCreatedAt()
        );
    }

    public SignInResponse toSignInResponse(String accessToken) {
        return new SignInResponse(
                accessToken
        );
    }

    public SignInResult toSignInResult(String accessToken, String refreshToken) {
        return new SignInResult(accessToken, refreshToken);
    }

    public RefreshResult toRefreshResult(String newAccessToken, String newRefreshToken) {
        return new RefreshResult(
                newAccessToken,
                newRefreshToken
        );
    }

    public RefreshResponse toRefreshResponse(String newAccessToken) {
        return new RefreshResponse(newAccessToken);
    }
}
