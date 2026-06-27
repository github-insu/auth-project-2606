package com.example.auth_server_2606.auth.repository.entity;

import com.example.auth_server_2606.auth.domain.identity.IdentityRole;
import com.example.auth_server_2606.auth.domain.identity.IdentityStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Table(name = "identities")
public class IdentityEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IdentityRole role;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IdentityStatus status;

    public static IdentityEntity create() {
        return new IdentityEntity(null, IdentityRole.ROLE_USER, IdentityStatus.ACTIVE);
    }
    public static IdentityEntity restore(Long id, IdentityRole role, IdentityStatus status) {
        return new IdentityEntity(id, role, status);
    }
}
