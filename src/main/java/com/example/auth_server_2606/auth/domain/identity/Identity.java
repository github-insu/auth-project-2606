package com.example.auth_server_2606.auth.domain.identity;

import java.time.Instant;
import java.util.Objects;

public class Identity {

    private Long id;
    private IdentityRole role;
    private IdentityStatus status;
    private final Instant createdAt;
    private Instant updatedAt;
    private Instant lastSignInAt;

    private Identity(Long id, IdentityRole role, IdentityStatus status, Instant createdAt, Instant updatedAt, Instant lastSignInAt) {
        Objects.requireNonNull(role);
        Objects.requireNonNull(status);
        Objects.requireNonNull(createdAt);
        Objects.requireNonNull(updatedAt);
        this.id = id;
        this.role = role;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.lastSignInAt = lastSignInAt;
    }

    public static Identity create(Instant now) {
        return new Identity(null, IdentityRole.ROLE_USER, IdentityStatus.ACTIVE, now, now, null);
    }

    public static Identity restore(Long id, IdentityRole role, IdentityStatus status, Instant createdAt, Instant updatedAt, Instant lastSignInAt) {
        Objects.requireNonNull(id);
        Objects.requireNonNull(role);
        Objects.requireNonNull(status);
        Objects.requireNonNull(createdAt);
        Objects.requireNonNull(updatedAt);
        Objects.requireNonNull(lastSignInAt);
        return new Identity(id, role, status, createdAt, updatedAt, lastSignInAt);
    }

    public void remove(Instant now) {
        if (!canRemove()) {
            throw new IllegalStateException("삭제 할 수 없는 상태입니다.");
        }

        this.status = IdentityStatus.REMOVED;
        this.updatedAt = now;
    }

    // TODO: role 변화 메서드 생성하기

    public Long getId() {
        return id;
    }

    public IdentityRole getRole() {
        return role;
    }

    public IdentityStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Instant getLastSignInAt() {
        return lastSignInAt;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        Identity identity = (Identity) obj;

        if (this.id == null || identity.id == null) {
            return false;
        }

        return Objects.equals(this.id, identity.id);
    }

    @Override
    public int hashCode() {
        return (id == null) ? System.identityHashCode(this) : id.hashCode();
    }

    private boolean canRemove() {
        return status != IdentityStatus.REMOVED;
    }
}
