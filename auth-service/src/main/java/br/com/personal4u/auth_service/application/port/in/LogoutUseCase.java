package br.com.personal4u.auth_service.application.port.in;

import java.util.UUID;

public interface LogoutUseCase {
    void logout(UUID userId);
}
