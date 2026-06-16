package com.example.auth_server_2606.repository;

import com.example.auth_server_2606.service.Identity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IdentityRepository extends JpaRepository<Identity, Long> {
    Identity findByEmail(String email);
}
