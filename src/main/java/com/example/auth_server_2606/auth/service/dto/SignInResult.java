package com.example.auth_server_2606.auth.service.dto;

public record SignInResult(
   String accessToken,
   String refreshToken
) {}
