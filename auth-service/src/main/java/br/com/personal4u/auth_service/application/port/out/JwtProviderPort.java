package br.com.personal4u.auth_service.application.port.out;

import br.com.personal4u.auth_service.domain.Credential;

public interface JwtProviderPort {
    String generateToken(Credential credential);
}
