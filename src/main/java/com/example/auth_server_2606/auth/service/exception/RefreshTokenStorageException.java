package com.example.auth_server_2606.auth.service.exception;

public class RefreshTokenStorageException extends RuntimeException {
    public RefreshTokenStorageException() {
        super("Refresh Token Storage failed");
    }

    public RefreshTokenStorageException(String message) {
        super(message);
    }

    public RefreshTokenStorageException(Throwable cause) {
        super("Refresh Token Storage failed", cause);
    }

    public RefreshTokenStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
