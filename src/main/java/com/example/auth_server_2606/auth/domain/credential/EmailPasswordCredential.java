package com.example.auth_server_2606.auth.domain.credential;

import com.example.auth_server_2606.auth.domain.credential.vo.Email;
import com.example.auth_server_2606.auth.domain.credential.vo.Password;

import java.util.Objects;

public class EmailPasswordCredential implements Credential{

    private final Long identityId;
    private final Email email;
    private final Password rawPassword;

    private EmailPasswordCredential(Long identityId, Email email, Password rawPassword) {
        this.identityId = identityId;
        this.email = email;
        this.rawPassword = rawPassword;
    }

    public static EmailPasswordCredential restore(Long identityId, Email email, Password rawPassword) {
        Objects.requireNonNull(identityId);
        Objects.requireNonNull(email);
        Objects.requireNonNull(rawPassword);
        return new EmailPasswordCredential(identityId, email, rawPassword);
    }

    @Override
    public long identityId() {
        return identityId;
    }

    public Email getEmail() {
        return email;
    }

    public Password getRawPassword() {
        return rawPassword;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        EmailPasswordCredential emailPasswordCredential = (EmailPasswordCredential) obj;

        if (this.identityId == null || emailPasswordCredential.identityId == null) {
            return false;
        }

        return Objects.equals(this.identityId, emailPasswordCredential.identityId);
    }

    @Override
    public int hashCode() {
        return (this.identityId == null) ? System.identityHashCode(this) : identityId.hashCode();
    }
}
