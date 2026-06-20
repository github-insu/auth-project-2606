package com.example.auth_server_2606.jwt.exception;

public class InvalidTokenSignatureException extends RuntimeException {

    public InvalidTokenSignatureException(Throwable cause) {
        super("Invalid Signature", cause);
    }

    public InvalidTokenSignatureException(String message, Throwable cause) {
        super(message, cause);
    }
}
