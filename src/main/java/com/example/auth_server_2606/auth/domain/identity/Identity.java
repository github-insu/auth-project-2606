package com.example.auth_server_2606.auth.domain.identity;

import java.util.Objects;

public class Identity {

    private Long id;
    private IdentityRole role;
    private IdentityStatus status;

    private Identity(Long id, IdentityRole role, IdentityStatus status) {
        Objects.requireNonNull(id);
        Objects.requireNonNull(role);
        this.id = id;
        this.role = role;
        this.status = status;
    }

    public static Identity create() {
        return new Identity(null, IdentityRole.ROLE_USER, IdentityStatus.ACTIVE);
    }

    public static Identity restore(Long id, IdentityRole role, IdentityStatus status) {
        Objects.requireNonNull(id);
        Objects.requireNonNull(role);
        Objects.requireNonNull(status);
        return new Identity(id, role, status);
    }

    public long getId() {
        return id;
    }

    public IdentityRole getRole() {
        return role;
    }

    public IdentityStatus getStatus() {
        return status;
    }

    // TODO: role과 status 변화 메서드 생성하기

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
}
