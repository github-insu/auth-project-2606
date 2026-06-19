package com.example.auth_server_2606.jwt.exception;

public class InvalidSignatureTokenException extends RuntimeException {

    public InvalidSignatureTokenException(Throwable cause) {
        super("Invalid Signature", cause);
    }

    public InvalidSignatureTokenException(String message, Throwable cause) {
        super(message, cause);
    }
}
