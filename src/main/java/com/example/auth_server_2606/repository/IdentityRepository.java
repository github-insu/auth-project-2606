package com.example.auth_server_2606.repository;

import com.example.auth_server_2606.service.Identity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IdentityRepository extends JpaRepository<Identity, Long> {
    Optional<Identity> findByEmail(String email);
}
