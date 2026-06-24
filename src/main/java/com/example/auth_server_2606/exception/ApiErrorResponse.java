package com.example.auth_server_2606.exception;

public record ApiErrorResponse(
        int statusValue,
        String status,
        String message
) {}
