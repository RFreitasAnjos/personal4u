package br.com.personal4u.auth_service.application.port.out;

import br.com.personal4u.auth_service.domain.UserRole;

import java.util.UUID;

public interface UserServicePort {
    void createUserProfile(UUID userId, String name, String email, UserRole role);
}
