package com.example.auth_server_2606.service;

import com.example.auth_server_2606.controller.dto.RegistryIdentityRequest;
import com.example.auth_server_2606.controller.dto.RegistryIdentityResponse;
import com.example.auth_server_2606.controller.dto.SignInRequest;
import com.example.auth_server_2606.jwt.JwtProvider;
import com.example.auth_server_2606.mapper.IdentityMapper;
import com.example.auth_server_2606.repository.IdentityRepository;
import com.example.auth_server_2606.repository.ValkeyRepository;
import com.example.auth_server_2606.service.dto.RefreshResult;
import com.example.auth_server_2606.service.dto.SignInResult;
import com.example.auth_server_2606.service.exception.AuthenticationFailedException;
import com.example.auth_server_2606.util.RefreshTokenGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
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
    private final RefreshTokenGenerator refreshTokenGenerator;
    private final ValkeyRepository valkeyRepository;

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
    public SignInResult signIn(SignInRequest request) {
        Identity identityByEmail = identityRepository.findByEmail(request.email())
                .orElseThrow(() -> new AuthenticationFailedException("사용자가 없습니다."));

        boolean isMatched = passwordEncoder.matches(request.rawPassword(), identityByEmail.getEncodedPassword());

        if (!isMatched) {
            throw new AuthenticationFailedException();
        }

        Instant now = Instant.now(clock);
        String createdAccessToken = jwtProvider.createAccessToken(identityByEmail.getId(), identityByEmail.getRole(), now);
        String createdRefreshToken = refreshTokenGenerator.generateSecureRandom();


        // TODO: Event 처리
        String refreshTokenHash = refreshTokenGenerator.generateRefreshHash(createdRefreshToken);
        valkeyRepository.saveRefreshToken(refreshTokenHash, String.valueOf(identityByEmail.getId()));

        return identityMapper.toSignInResult(createdAccessToken, createdRefreshToken);
    }

    public void signOut(String refreshToken) {

        String identityId = SecurityContextHolder.getContext().getAuthentication().getName();
        String refreshTokenHash = refreshTokenGenerator.generateRefreshHash(refreshToken);
        String identityIdInCache = valkeyRepository.findIdentityId(refreshTokenHash);

        if (identityIdInCache == null) {
            return;
        }

        if (!identityId.equals(identityIdInCache)) {
            throw new AuthenticationFailedException("사용자가 불일치합니다.");
        }

        valkeyRepository.delete(refreshTokenHash);
        return;
    }

    public RefreshResult refresh(String refreshToken) {
        String refreshTokenHash = refreshTokenGenerator.generateRefreshHash(refreshToken);
        String findIdentityId = valkeyRepository.findIdentityId(refreshTokenHash);

        if (findIdentityId == null) {
            throw new AuthenticationFailedException("로그인이 필요합니다.");
        }

        Identity identityById = identityRepository.findById(Long.getLong(findIdentityId)).orElseThrow(
                () -> new AuthenticationFailedException("사용자가 없습니다.")
        );

        Instant now = Instant.now(clock);
        String newAccessToken = jwtProvider.createAccessToken(identityById.getId(), identityById.getRole(), now);
        String newRefreshToken = refreshTokenGenerator.generateSecureRandom();

        // TODO: Event 처리
        String newRefreshTokenHash = refreshTokenGenerator.generateRefreshHash(newRefreshToken);
        valkeyRepository.delete(refreshTokenHash);
        valkeyRepository.saveRefreshToken(newRefreshTokenHash, String.valueOf(identityById.getId()));

        return identityMapper.toRefreshResult(newAccessToken, newRefreshToken);
    }
}
