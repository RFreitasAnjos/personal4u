package br.com.personal4u.auth_service.application.port.out;

import br.com.personal4u.auth_service.domain.Credential;

import java.util.Optional;

public interface CredentialRepositoryPort {
    Credential save(Credential credential);
    Optional<Credential> findByEmail(String email);
    boolean existsByEmail(String email);
}