package com.example.auth_server_2606.controller.dto;

import java.time.Instant;

public record RegistryIdentityResponse(
        long id,
        String email,
        Instant createdAt
) {
}
