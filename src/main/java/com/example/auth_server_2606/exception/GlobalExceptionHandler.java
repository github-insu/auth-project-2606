package com.example.auth_server_2606.exception;

import com.example.auth_server_2606.auth.service.exception.AuthenticationFailedException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AuthenticationFailedException.class)
    public ApiErrorResponse handleAuthenticationFailed(
            AuthenticationFailedException exception
    ) {
        return new ApiErrorResponse(
                HttpStatus.UNAUTHORIZED.value(),
                HttpStatus.UNAUTHORIZED.name(),
                "아이디 또는 비밀번호가 올바르지 않습니다."
        );
    }
}
