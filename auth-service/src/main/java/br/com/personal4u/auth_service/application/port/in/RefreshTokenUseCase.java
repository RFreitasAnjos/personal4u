package br.com.personal4u.auth_service.application.port.in;

import br.com.personal4u.auth_service.application.dto.AuthResult;

public interface RefreshTokenUseCase {
    AuthResult refreshToken(String rawRefreshToken);
}
