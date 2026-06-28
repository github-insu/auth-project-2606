package com.example.auth_server_2606.auth.service;

import com.example.auth_server_2606.auth.controller.dto.RegistryRequest;
import com.example.auth_server_2606.auth.controller.dto.SignInRequest;
import com.example.auth_server_2606.auth.domain.credential.vo.Email;
import com.example.auth_server_2606.auth.domain.credential.vo.Password;
import com.example.auth_server_2606.auth.domain.identity.Identity;
import com.example.auth_server_2606.auth.mapper.IdentityMapper;
import com.example.auth_server_2606.auth.repository.EmailPasswordCredentialRepository;
import com.example.auth_server_2606.auth.repository.IdentityRepository;
import com.example.auth_server_2606.auth.repository.ValkeyRepository;
import com.example.auth_server_2606.auth.repository.entity.EmailPasswordCredentialEntity;
import com.example.auth_server_2606.auth.repository.entity.IdentityEntity;
import com.example.auth_server_2606.auth.service.dto.RefreshResult;
import com.example.auth_server_2606.auth.service.dto.RegistryResult;
import com.example.auth_server_2606.auth.service.dto.SignInResult;
import com.example.auth_server_2606.auth.service.exception.AuthenticationFailedException;
import com.example.auth_server_2606.auth.service.exception.RefreshTokenStorageException;
import com.example.auth_server_2606.jwt.JwtProvider;
import com.example.auth_server_2606.jwt.RefreshTokenGenerator;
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
public class AuthService {

    private final IdentityRepository identityRepository;
    private final EmailPasswordCredentialRepository emailPasswordCredentialRepository;
    private final Clock clock;
    private final PasswordEncoder passwordEncoder;
    private final IdentityMapper identityMapper;
    private final JwtProvider jwtProvider;
    private final RefreshTokenGenerator refreshTokenGenerator;
    private final ValkeyRepository valkeyRepository;

    @Transactional
    public RegistryResult registry(RegistryRequest request) {

        Email email = Email.of(request.email());
        Password rawPassword = Password.of(request.rawPassword());
        String hashedPassword = passwordEncoder.encode(rawPassword.value());
        Instant now = Instant.now(clock);

        Identity identity = Identity.create(now);
        IdentityEntity identityEntity = IdentityEntity.from(identity);
        IdentityEntity savedIdentityEntity = identityRepository.save(identityEntity);

        EmailPasswordCredentialEntity emailPasswordCredentialEntity = EmailPasswordCredentialEntity.create(
                identityEntity,
                email.value(),
                hashedPassword
        );
        emailPasswordCredentialRepository.save(emailPasswordCredentialEntity);

        return identityMapper.toRegistryResult(savedIdentityEntity);
    }

    // TODO: Credential 객체가 늘어나면 CredentialManager 같은 클래스로 관리하기
    @Transactional
    public SignInResult signIn(SignInRequest request) {

        Email email = Email.of(request.email());
        Password rawPassword = Password.of(request.rawPassword());

        EmailPasswordCredentialEntity credentialEntityByEmail = emailPasswordCredentialRepository.findByEmail(email.value())
                .orElseThrow(AuthenticationFailedException::new);

        isMatchedByPassword(rawPassword.value(), credentialEntityByEmail.getHashedPassword());

        Instant now = Instant.now(clock);
        IdentityEntity identityEntityById = identityRepository.findById(credentialEntityByEmail.getIdentityEntity().getId())
                .orElseThrow(AuthenticationFailedException::new);

        if (identityEntityById.isRemoved()) {
            throw new AuthenticationFailedException("사용자가 없습니다.");
        }
        identityEntityById.updateLastSignInAt(now);

        String newAccessToken = jwtProvider.createAccessToken(identityEntityById.getId(), identityEntityById.getRole(), now);
        String newRefreshToken = refreshTokenGenerator.generateSecureRandom();
        String hashedRefreshToken = refreshTokenGenerator.generateHashedRefreshToken(newRefreshToken);

        try {
            valkeyRepository.saveRefreshToken(hashedRefreshToken, String.valueOf(credentialEntityByEmail.getIdentityEntity().getId()));
        } catch (Exception e) {
            throw new RefreshTokenStorageException(e);
        }

        return identityMapper.toSignInResult(newAccessToken, newRefreshToken);
    }

    @Transactional(readOnly = true)
    public void signOut(Long identityId, String refreshToken) {

        String hashedRefreshTokenHash = refreshTokenGenerator.generateHashedRefreshToken(refreshToken);

        try {
            String identityIdByToken = valkeyRepository.findIdentityId(hashedRefreshTokenHash);

            if (identityIdByToken == null) {
                return;
            }

            if (identityId == null || !identityId.toString().equals(identityIdByToken)) {
                throw new AuthenticationFailedException();
            }

            valkeyRepository.delete(hashedRefreshTokenHash);
        } catch (Exception e) {
            throw new RefreshTokenStorageException(e);
        }
    }

    @Transactional
    public void secession(Long identityId, String refreshToken) {
        IdentityEntity identityEntityById = identityRepository.findById(identityId)
                .orElseThrow(AuthenticationFailedException::new);

        identityRemove(identityEntityById);

        String hashedRefreshToken = refreshTokenGenerator.generateHashedRefreshToken(refreshToken);
        try {
            String identityIdByToken = valkeyRepository.findIdentityId(hashedRefreshToken);

            if (identityIdByToken == null) {
                return;
            }

            valkeyRepository.delete(hashedRefreshToken);
        } catch (Exception e) {
            throw new RefreshTokenStorageException(e);
        }
    }

    @Transactional(readOnly = true)
    public RefreshResult refresh(String refreshToken) {
        String hashedRefreshToken = refreshTokenGenerator.generateHashedRefreshToken(refreshToken);
        String identityIdByToken;
        try {
            identityIdByToken = valkeyRepository.findIdentityId(hashedRefreshToken);
        } catch (Exception e) {
            throw new RefreshTokenStorageException(e);
        }

        if (identityIdByToken == null) {
            throw new AuthenticationFailedException("로그인이 필요합니다.");
        }

        IdentityEntity identityEntityById = identityRepository.findById(Long.parseLong(identityIdByToken))
                .orElseThrow(AuthenticationFailedException::new);

        Instant now = Instant.now(clock);
        String newAccessToken = jwtProvider.createAccessToken(identityEntityById.getId(), identityEntityById.getRole(), now);
        String newRefreshToken = refreshTokenGenerator.generateSecureRandom();
        String newHashedRefreshToken = refreshTokenGenerator.generateHashedRefreshToken(newRefreshToken);

        try {
            valkeyRepository.delete(hashedRefreshToken);
            valkeyRepository.saveRefreshToken(newHashedRefreshToken, String.valueOf(identityEntityById.getId()));
        } catch (Exception e) {
            throw new RefreshTokenStorageException(e);
        }

        return identityMapper.toRefreshResult(newAccessToken, newRefreshToken);
    }

    private void isMatchedByPassword(String rawPassword, String hashedPassword) {
        if (!passwordEncoder.matches(rawPassword, hashedPassword)) {
            throw new AuthenticationFailedException();
        }
    }

    private void identityRemove(IdentityEntity identityEntity) {

        Identity identityById = Identity.restore(
                identityEntity.getId(),
                identityEntity.getRole(),
                identityEntity.getStatus(),
                identityEntity.getCreatedAt(),
                identityEntity.getUpdatedAt(),
                identityEntity.getLastSignInAt()
        );

        Instant now = Instant.now(clock);
        identityById.remove(now);
        identityEntity.remove(now);
    }
}
