package com.example.auth_server_2606.auth.repository.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Table(name = "email_password_credentials")
public class EmailPasswordCredentialEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "identity_id")
    private IdentityEntity identityEntity;
    @Column(nullable = false, unique = true)
    private String email;
    @Column(nullable = false)
    private String hashedPassword;
    Instant createdAt;

    public static EmailPasswordCredentialEntity create(IdentityEntity identityEntity, String email, String hashedPassword, Instant createdAt) {
        return new EmailPasswordCredentialEntity(null, identityEntity, email, hashedPassword, createdAt);
    }

    public static EmailPasswordCredentialEntity restore(Long id, IdentityEntity identityEntity, String email, String hashedPassword, Instant createdAt) {
        return new EmailPasswordCredentialEntity(id, identityEntity, email, hashedPassword, createdAt);
    }
}
