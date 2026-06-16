package com.example.auth_server_2606.controller.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RegistryIdentityRequest(
        @NotBlank(message = "이메일 입력은 필수입니다.")
        @Email(message = "이메일 형식을 지켜주세요.")
        String email,
        @NotBlank(message = "비밀번호 입력은 필수입니다.")
        String rawPassword
) {
}
