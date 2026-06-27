package com.example.auth_server_2606.auth.controller.dto;

import com.example.auth_server_2606.auth.domain.identity.IdentityRole;
import com.example.auth_server_2606.auth.domain.identity.IdentityStatus;

import java.time.Instant;

public record RegistryResponse(
        long id,
        IdentityRole role,
        IdentityStatus status
) {
}
