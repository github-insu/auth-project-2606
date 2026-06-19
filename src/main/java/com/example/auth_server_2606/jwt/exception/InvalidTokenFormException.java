package com.example.auth_server_2606.jwt.exception;

public class InvalidTokenFormException extends RuntimeException {

    public InvalidTokenFormException(Throwable cause) {
        super("Invalid Token Form", cause);
    }

    public InvalidTokenFormException(String message, Throwable cause) {
        super(message, cause);
    }
}
