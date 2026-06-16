package com.example.auth_server_2606.service;

import com.example.auth_server_2606.controller.dto.RegistryIdentityRequest;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Table(name = "identities")
public class Identity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "identity_id")
    private Long id;
    @Column(nullable = false)
    private String email;
    @Column(nullable = false)
    private String encodedPassword;
    @Column(nullable = false)
    Instant createdAt;
}
