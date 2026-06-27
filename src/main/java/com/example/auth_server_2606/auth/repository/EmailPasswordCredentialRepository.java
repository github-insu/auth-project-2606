package com.example.auth_server_2606.auth.repository;

import com.example.auth_server_2606.auth.repository.entity.EmailPasswordCredentialEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmailPasswordCredentialRepository extends JpaRepository<EmailPasswordCredentialEntity, Long> {
    Optional<EmailPasswordCredentialEntity> findByEmail(String email);
}
