package com.example.auth_server_2606.auth.domain.credential.vo;

import java.util.Objects;

public final class Email {

    private final String value;

    private Email(String value) {
        validateEmail(value);
        this.value = value;
    }

    public static Email of(String value) {
        return new Email(value);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        Email email = (Email) obj;

        return Objects.equals(this.value, email.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    private void validateEmail(String value) {
        String normalized = value.strip();

        if (normalized.isBlank()) {
            throw new IllegalArgumentException("유효한 이메일을 입력해주세요.");
        }
    }
}
