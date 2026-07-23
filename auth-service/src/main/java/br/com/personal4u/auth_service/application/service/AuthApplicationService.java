package br.com.personal4u.auth_service.application.service;

import br.com.personal4u.auth_service.application.dto.*;
import br.com.personal4u.auth_service.application.event.UserCreatedEvent;
import br.com.personal4u.auth_service.application.port.in.*;
import br.com.personal4u.auth_service.application.port.out.*;
import br.com.personal4u.auth_service.domain.Credential;
import br.com.personal4u.auth_service.domain.RefreshToken;
import br.com.personal4u.auth_service.domain.UserRole;
import br.com.personal4u.auth_service.domain.exception.EmailAlreadyExistsException;
import br.com.personal4u.auth_service.domain.exception.InvalidCredentialsException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthApplicationService
        implements RegisterUseCase, AuthenticateUseCase, ChangePasswordUseCase,
                   RefreshTokenUseCase, LogoutUseCase {

    private final CredentialRepositoryPort    credentialRepository;
    private final RefreshTokenRepositoryPort  refreshTokenRepository;
    private final EventPublisherPort          eventPublisher;
    private final JwtProviderPort             jwtProvider;
    private final PasswordEncoder             passwordEncoder;

    @Override
    @Transactional
    public AuthResult register(RegisterCommand command) {
        if (credentialRepository.existsByEmail(command.email())) {
            throw new EmailAlreadyExistsException(command.email());
        }

        UUID userId     = UUID.randomUUID();
        String hash     = passwordEncoder.encode(command.rawPassword());
        Credential cred = new Credential(userId, command.email(), hash, UserRole.USER);
        credentialRepository.save(cred);

        eventPublisher.publishUserCreated(
                UserCreatedEvent.of(userId, command.name(), command.email(), UserRole.USER.name())
        );

        String rawRefresh = generateAndSaveRefreshToken(userId, command.email());
        return AuthResult.of(userId, jwtProvider.generateToken(cred), rawRefresh);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResult authenticate(LoginCommand command) {
        Credential cred = credentialRepository.findByEmail(command.email())
                .orElseThrow(InvalidCredentialsException::new);

        if (!cred.isActive()) throw new InvalidCredentialsException();

        if (!passwordEncoder.matches(command.rawPassword(), cred.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        String rawRefresh = generateAndSaveRefreshToken(cred.getUserId(), cred.getEmail());
        return AuthResult.of(cred.getUserId(), jwtProvider.generateToken(cred), rawRefresh);
    }

    @Override
    @Transactional
    public void changePassword(ChangePasswordCommand command) {
        Credential cred = credentialRepository.findByEmail(command.email())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(command.currentPassword(), cred.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        cred.changePassword(passwordEncoder.encode(command.newPassword()));
        credentialRepository.save(cred);
    }

    @Override
    @Transactional
    public AuthResult refreshToken(String rawRefreshToken) {
        RefreshToken existing = refreshTokenRepository.findByToken(rawRefreshToken)
                .orElseThrow(InvalidCredentialsException::new);

        if (!existing.isValid()) {
            existing.revoke();
            refreshTokenRepository.save(existing);
            throw new InvalidCredentialsException();
        }

        // Rotacao: revoga o token atual e emite um novo par
        existing.revoke();
        refreshTokenRepository.save(existing);

        Credential cred = credentialRepository.findByEmail(existing.getEmail())
                .orElseThrow(InvalidCredentialsException::new);

        if (!cred.isActive()) throw new InvalidCredentialsException();

        String newRefresh = generateAndSaveRefreshToken(cred.getUserId(), cred.getEmail());
        return AuthResult.of(cred.getUserId(), jwtProvider.generateToken(cred), newRefresh);
    }

    @Override
    @Transactional
    public void logout(UUID userId) {
        refreshTokenRepository.revokeAllByUserId(userId);
    }

    private String generateAndSaveRefreshToken(UUID userId, String email) {
        String raw = UUID.randomUUID().toString();
        RefreshToken rt = new RefreshToken(
                UUID.randomUUID(), raw, userId, email,
                Instant.now().plus(7, ChronoUnit.DAYS)
        );
        refreshTokenRepository.save(rt);
        return raw;
    }
}

    // @Override
    // @Transactional
    // public AuthResult register(RegisterCommand command) {
    //     if (credentialRepository.existsByEmail(command.email())) {
    //         throw new EmailAlreadyExistsException(command.email());
    //     }

    //     UUID userId    = UUID.randomUUID();
    //     String hash    = passwordEncoder.encode(command.rawPassword());
    //     Credential cred = new Credential(userId, command.email(), hash, UserRole.USER);
    //     credentialRepository.save(cred);

    //     eventPublisher.publishUserCreated(
    //             UserCreatedEvent.of(userId, command.name(), command.email(), UserRole.USER.name())
    //     );

    //     return AuthResult.of(userId, jwtProvider.generateToken(cred));
    // }

    // @Override
    // @Transactional(readOnly = true)
    // public AuthResult authenticate(LoginCommand command) {
    //     Credential cred = credentialRepository.findByEmail(command.email())
    //             .orElseThrow(InvalidCredentialsException::new);

    //     if (!cred.isActive()) throw new InvalidCredentialsException();

    //     if (!passwordEncoder.matches(command.rawPassword(), cred.getPasswordHash())) {
    //         throw new InvalidCredentialsException();
    //     }

    //     return AuthResult.of(cred.getUserId(), jwtProvider.generateToken(cred));
    // }

    // @Override
    // @Transactional
    // public void changePassword(ChangePasswordCommand command) {
    //     Credential cred = credentialRepository.findByEmail(command.email())
    //             .orElseThrow(InvalidCredentialsException::new);

    //     if (!passwordEncoder.matches(command.currentPassword(), cred.getPasswordHash())) {
    //         throw new InvalidCredentialsException();
    //     }

    //     cred.changePassword(passwordEncoder.encode(command.newPassword()));
    //     credentialRepository.save(cred);
    // }
