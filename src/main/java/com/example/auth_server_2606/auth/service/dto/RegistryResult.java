package com.example.auth_server_2606.auth.service.dto;

import com.example.auth_server_2606.auth.domain.identity.IdentityRole;
import com.example.auth_server_2606.auth.domain.identity.IdentityStatus;

public record RegistryResult(
        long id,
        IdentityRole role,
        IdentityStatus status
) {
}
