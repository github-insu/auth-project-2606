package com.example.auth_server_2606.service;

import com.example.auth_server_2606.controller.dto.RegistryIdentityRequest;
import com.example.auth_server_2606.controller.dto.RegistryIdentityResponse;
import com.example.auth_server_2606.mapper.IdentityMapper;
import com.example.auth_server_2606.repository.IdentityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class IdentityService {

    private final IdentityRepository identityRepository;
    private final Clock clock;
    private final PasswordEncoder passwordEncoder;
    private final IdentityMapper identityMapper;

    @Transactional
    public RegistryIdentityResponse registry(RegistryIdentityRequest request) {

        String encodedPassword = passwordEncoder.encode(request.rawPassword());
        Instant now = Instant.now(clock);

        Identity identity = identityMapper.createEntity(
                request.email(),
                encodedPassword,
                now
        );
        log.info("encoded password: {}", identity.getEncodedPassword());

        return identityMapper.toRegistryResponse(identityRepository.save(identity));
    }
}
