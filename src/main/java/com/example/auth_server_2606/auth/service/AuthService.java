package com.example.auth_server_2606.auth.service;

import com.example.auth_server_2606.auth.controller.dto.RegistryRequest;
import com.example.auth_server_2606.auth.controller.dto.SignInRequest;
import com.example.auth_server_2606.auth.domain.credential.EmailPasswordCredential;
import com.example.auth_server_2606.auth.domain.credential.vo.Email;
import com.example.auth_server_2606.auth.domain.credential.vo.Password;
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

        IdentityEntity identityEntity = IdentityEntity.create();
        IdentityEntity savedIdentityEntity = identityRepository.save(identityEntity);

        EmailPasswordCredentialEntity emailPasswordCredentialEntity = EmailPasswordCredentialEntity.create(
                identityEntity,
                email.value(),
                hashedPassword,
                now
        );
        emailPasswordCredentialRepository.save(emailPasswordCredentialEntity);

        return identityMapper.toRegistryResult(savedIdentityEntity);
    }

    // TODO: Credential 객체가 늘어나면 CredentialManager 같은 클래스로 관리하기
    @Transactional(readOnly = true)
    public SignInResult signIn(SignInRequest request) {

        Email email = Email.of(request.email());
        Password rawPassword = Password.of(request.rawPassword());

        String hashedPassword = passwordEncoder.encode(rawPassword.value());

        EmailPasswordCredentialEntity credentialEntityByEmail = emailPasswordCredentialRepository.findByEmail(email.value())
                .orElseThrow(() -> new AuthenticationFailedException("사용자가 없습니다."));

        boolean isMatched = passwordEncoder.matches(
                rawPassword.value(),
                credentialEntityByEmail.getHashedPassword()
        );

        if (!isMatched) {
            throw new AuthenticationFailedException("사용자가 없습니다.");
        }

        Instant now = Instant.now(clock);
        IdentityEntity identityEntityById = identityRepository.findById(credentialEntityByEmail.getIdentityEntity().getId())
                .orElseThrow(() -> new AuthenticationFailedException("사용자가 없습니다.")
        );
        String newAccessToken = jwtProvider.createAccessToken(identityEntityById.getId(), identityEntityById.getRole(), now);
        String newRefreshToken = refreshTokenGenerator.generateSecureRandom();
        String hashedRefreshToken = refreshTokenGenerator.generateHashedRefreshToken(newRefreshToken);
        valkeyRepository.saveRefreshToken(hashedRefreshToken, String.valueOf(credentialEntityByEmail.getIdentityEntity().getId()));

        return identityMapper.toSignInResult(newAccessToken, newRefreshToken);
    }

    @Transactional(readOnly = true)
    public void signOut(Long identityId, String refreshToken) {

        String hashedRefreshTokenHash = refreshTokenGenerator.generateHashedRefreshToken(refreshToken);
        String identityIdByToken = valkeyRepository.findIdentityId(hashedRefreshTokenHash);

        if (identityIdByToken == null) {
            return;
        }

        if (identityId == null || !identityId.toString().equals(identityIdByToken)) {
            throw new AuthenticationFailedException("사용자가 없습니다.");
        }

        valkeyRepository.delete(hashedRefreshTokenHash);
    }

    @Transactional(readOnly = true)
    public RefreshResult refresh(String refreshToken) {
        String hashedRefreshToken = refreshTokenGenerator.generateHashedRefreshToken(refreshToken);
        String identityIdByToken = valkeyRepository.findIdentityId(hashedRefreshToken);

        if (identityIdByToken == null) {
            throw new AuthenticationFailedException("로그인이 필요합니다.");
        }

        IdentityEntity identityEntityById = identityRepository.findById(Long.parseLong(identityIdByToken)).orElseThrow(
                () -> new AuthenticationFailedException("사용자가 없습니다.")
        );

        Instant now = Instant.now(clock);
        String newAccessToken = jwtProvider.createAccessToken(identityEntityById.getId(), identityEntityById.getRole(), now);
        String newRefreshToken = refreshTokenGenerator.generateSecureRandom();
        String newHashedRefreshToken = refreshTokenGenerator.generateHashedRefreshToken(newRefreshToken);

        valkeyRepository.delete(hashedRefreshToken);
        valkeyRepository.saveRefreshToken(newHashedRefreshToken, String.valueOf(identityEntityById.getId()));

        return identityMapper.toRefreshResult(newAccessToken, newRefreshToken);
    }
}
