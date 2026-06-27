package com.example.auth_server_2606.auth.domain.credential.vo;

import java.util.Objects;

public final class Password {

    private final String value;

    private Password(String value) {
        validatePassword(value);
        this.value = value;
    }

    public static Password of(String value) {
        return new Password(value);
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

        Password password = (Password) obj;
        return Objects.equals(this.value, password.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    private void validatePassword(String value) {
        String normalized = value.strip();

        if (normalized.isBlank()) {
            throw new IllegalArgumentException("유효한 비밀번호를 입력해주세요.");
        }
    }
}
