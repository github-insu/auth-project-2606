package com.example.auth_server_2606.service;

import com.example.auth_server_2606.controller.dto.SignInRequest;
import com.example.auth_server_2606.controller.dto.SignInResponse;
import com.example.auth_server_2606.controller.dto.RegistryIdentityRequest;
import com.example.auth_server_2606.controller.dto.RegistryIdentityResponse;
import com.example.auth_server_2606.jwt.JwtProvider;
import com.example.auth_server_2606.mapper.IdentityMapper;
import com.example.auth_server_2606.repository.IdentityRepository;
import com.example.auth_server_2606.service.exception.AuthenticationFailedException;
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
    private final JwtProvider jwtProvider;

    @Transactional
    public RegistryIdentityResponse registry(RegistryIdentityRequest request) {

        String encodedPassword = passwordEncoder.encode(request.rawPassword());
        Instant now = Instant.now(clock);

        Identity identity = identityMapper.createEntity(
                request.email(),
                encodedPassword,
                now
        );

        return identityMapper.toRegistryResponse(identityRepository.save(identity));
    }

    @Transactional
    public SignInResponse signIn(SignInRequest request) {
        Identity identityByEmail = identityRepository.findByEmail(request.email())
                .orElseThrow(() -> new AuthenticationFailedException("사용자가 없습니다."));

        boolean isMatched = passwordEncoder.matches(request.rawPassword(), identityByEmail.getEncodedPassword());

        if (!isMatched) {
            throw new AuthenticationFailedException();
        }

        Instant now = Instant.now(clock);
        String createdAccessToken = jwtProvider.createAccessToken(identityByEmail.getId(), identityByEmail.getRole(), now);

        return identityMapper.toSignInResponse(createdAccessToken);
    }
}
