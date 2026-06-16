package com.example.auth_server_2606.Exception;

import org.springframework.http.HttpStatus;

public record ApiErrorResponse(
        HttpStatus status,
        String message
) {}
