package com.example.auth_server_2606.service.dto;

public record SignInResult(
   String accessToken,
   String refreshToken
) {}
