package com.example.auth_server_2606.controller.dto;

import com.example.auth_server_2606.service.IdentityRole;

import java.time.Instant;

public record RegistryIdentityResponse(
        long id,
        String email,
        IdentityRole role,
        Instant createdAt
) {
}
