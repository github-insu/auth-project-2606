package com.example.auth_server_2606.auth.service.dto;

public record RefreshResult(
        String newAccessToken,
        String newRefreshToken
) {
}
