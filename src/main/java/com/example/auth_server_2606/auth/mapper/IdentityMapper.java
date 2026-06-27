package com.example.auth_server_2606.auth.mapper;

import com.example.auth_server_2606.auth.controller.dto.RefreshResponse;
import com.example.auth_server_2606.auth.controller.dto.RegistryResponse;
import com.example.auth_server_2606.auth.controller.dto.SignInResponse;
import com.example.auth_server_2606.auth.domain.identity.Identity;
import com.example.auth_server_2606.auth.domain.identity.IdentityRole;
import com.example.auth_server_2606.auth.repository.entity.IdentityEntity;
import com.example.auth_server_2606.auth.service.dto.RefreshResult;
import com.example.auth_server_2606.auth.service.dto.RegistryResult;
import com.example.auth_server_2606.auth.service.dto.SignInResult;
import org.springframework.stereotype.Component;

@Component
public class IdentityMapper {

    public RegistryResult toRegistryResult(IdentityEntity identityEntity) {
        return new RegistryResult(
                identityEntity.getId(),
                identityEntity.getRole(),
                identityEntity.getStatus()
        );
    }

    public RegistryResponse toRegistryResponse(RegistryResult RegistryResult) {
        return new RegistryResponse(
                RegistryResult.id(),
                RegistryResult.role(),
                RegistryResult.status()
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
