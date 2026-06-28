package com.example.auth_server_2606.auth.service.exception;

public class AuthenticationFailedException extends RuntimeException{

    public AuthenticationFailedException() {
        super("Authentication failed.");
    }

    public AuthenticationFailedException(String message) {
        super(message);
    }

    public AuthenticationFailedException(Throwable cause) {
        super("Authentication failed", cause);
    }

    public AuthenticationFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
