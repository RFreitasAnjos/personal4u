package br.com.personal4u.user_service.application.dto;

import java.util.UUID;

import br.com.personal4u.user_service.domain.model.UserRole;

public record CreateUserCommand(
    UUID     id,
    UUID     tenantId,
    String   name,
    String   email,
    UserRole role
) {}
