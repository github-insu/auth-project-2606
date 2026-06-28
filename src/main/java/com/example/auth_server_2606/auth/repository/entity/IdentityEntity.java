package com.example.auth_server_2606.auth.repository.entity;

import com.example.auth_server_2606.auth.domain.identity.Identity;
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

import java.time.Instant;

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
    @Column(updatable = false)
    Instant createdAt;
    Instant updatedAt;
    Instant lastSignInAt;

    public static IdentityEntity from(Identity identity) {
        Long id = (identity.getId() != null) ? identity.getId() : null;

        return new IdentityEntity(
                id,
                identity.getRole(),
                identity.getStatus(),
                identity.getCreatedAt(),
                identity.getUpdatedAt(),
                identity.getLastSignInAt()
        );
    }

    public void updateLastSignInAt(Instant now) {
        this.lastSignInAt = now;
    }

    public boolean isRemoved() {
        return status == IdentityStatus.REMOVED;
    }

    public void remove(Instant now) {
        if (!canRemove()) {
            throw new IllegalStateException("삭제 할 수 없는 상태입니다.");
        }

        this.status = IdentityStatus.REMOVED;
        this.updatedAt = now;
    }

    private boolean canRemove() {
        return status != IdentityStatus.REMOVED;
    }
}
