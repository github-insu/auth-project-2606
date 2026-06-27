package com.example.auth_server_2606.auth.repository;

import com.example.auth_server_2606.auth.repository.entity.IdentityEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IdentityRepository extends JpaRepository<IdentityEntity, Long> {
}
