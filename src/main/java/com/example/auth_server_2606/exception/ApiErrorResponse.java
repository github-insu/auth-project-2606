package com.example.auth_server_2606.exception;

import org.springframework.http.HttpStatus;

public record ApiErrorResponse(
        HttpStatus status,
        String message
) {}
