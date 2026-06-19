package com.example.auth_server_2606.service;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Table(name = "identities", indexes = @Index(name = "idx_identity_email", columnList = "email"))
public class Identity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "identity_id")
    private Long id;
    @Column(nullable = false)
    private String email;
    @Column(nullable = false)
    private String encodedPassword;
    @Enumerated(EnumType.STRING)
    private IdentityRole role;
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
}
