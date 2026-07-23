package br.com.personal4u.auth_service.adapter.out.persistence;

import br.com.personal4u.auth_service.application.port.out.CredentialRepositoryPort;
import br.com.personal4u.auth_service.domain.Credential;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CredentialPersistenceAdapter implements CredentialRepositoryPort {

    private final CredentialJpaRepository jpaRepository;

    @Override
    public Credential save(Credential credential) {
        return toDomain(jpaRepository.save(toEntity(credential)));
    }

    @Override
    public Optional<Credential> findByEmail(String email) {
        return jpaRepository.findByEmail(email).map(this::toDomain);
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpaRepository.existsByEmail(email);
    }

    private CredentialJpaEntity toEntity(Credential c) {
        CredentialJpaEntity e = new CredentialJpaEntity();
        e.setUserId(c.getUserId());
        e.setEmail(c.getEmail());
        e.setPasswordHash(c.getPasswordHash());
        e.setRole(c.getRole());
        e.setActive(c.isActive());
        return e;
    }

    private Credential toDomain(CredentialJpaEntity e) {
        Credential c = new Credential(e.getUserId(), e.getEmail(), e.getPasswordHash(), e.getRole());
        if (!e.isActive()) c.deactivate();
        return c;
    }
}
