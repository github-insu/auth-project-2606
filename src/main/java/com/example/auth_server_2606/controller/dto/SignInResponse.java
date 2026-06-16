package com.example.auth_server_2606.controller.dto;

import java.time.Instant;

public record SignInResponse(
        long id,
        Instant createdAt
) {
}
