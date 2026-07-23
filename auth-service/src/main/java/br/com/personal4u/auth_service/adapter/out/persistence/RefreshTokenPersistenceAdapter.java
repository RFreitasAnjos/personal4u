package br.com.personal4u.auth_service.adapter.out.persistence;

import br.com.personal4u.auth_service.application.port.out.RefreshTokenRepositoryPort;
import br.com.personal4u.auth_service.domain.RefreshToken;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class RefreshTokenPersistenceAdapter implements RefreshTokenRepositoryPort {

    private final RefreshTokenJpaRepository jpaRepository;

    @Override
    public RefreshToken save(RefreshToken rt) {
        return toDomain(jpaRepository.save(toEntity(rt)));
    }

    @Override
    public Optional<RefreshToken> findByToken(String token) {
        return jpaRepository.findByToken(token).map(this::toDomain);
    }

    @Override
    @Transactional
    public void revokeAllByUserId(UUID userId) {
        jpaRepository.revokeAllByUserId(userId);
    }

    private RefreshTokenJpaEntity toEntity(RefreshToken rt) {
        RefreshTokenJpaEntity e = new RefreshTokenJpaEntity();
        e.setId(rt.getId());
        e.setToken(rt.getToken());
        e.setUserId(rt.getUserId());
        e.setEmail(rt.getEmail());
        e.setExpiresAt(rt.getExpiresAt());
        e.setRevoked(rt.isRevoked());
        return e;
    }

    private RefreshToken toDomain(RefreshTokenJpaEntity e) {
        RefreshToken rt = new RefreshToken(e.getId(), e.getToken(), e.getUserId(), e.getEmail(), e.getExpiresAt());
        if (e.isRevoked()) rt.revoke();
        return rt;
    }
}
