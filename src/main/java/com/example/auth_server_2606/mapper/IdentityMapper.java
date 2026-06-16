package com.example.auth_server_2606.mapper;

import com.example.auth_server_2606.controller.dto.SignInResponse;
import com.example.auth_server_2606.controller.dto.RegistryIdentityResponse;
import com.example.auth_server_2606.service.Identity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
public class IdentityMapper {

    public Identity createEntity(String email, String encodedPassword, Instant now) {
        return new Identity(
                null,
                email,
                encodedPassword,
                now
        );
    }

    public RegistryIdentityResponse toRegistryResponse(Identity identity) {
        return new RegistryIdentityResponse(
                identity.getId(),
                identity.getEmail(),
                identity.getCreatedAt()
        );
    }

    public SignInResponse toSignInResponse(Identity identity) {
        return new SignInResponse(
                identity.getId(),
                identity.getCreatedAt()
        );
    }
}
