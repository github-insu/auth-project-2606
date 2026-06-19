package com.example.auth_server_2606.jwt.exception;

public class ExpiredTokenException extends RuntimeException{

    public ExpiredTokenException(Throwable cause) {
        super("Token is Expired", cause);
    }

    public ExpiredTokenException(String message, Throwable cause) {
        super(message, cause);
    }
}
