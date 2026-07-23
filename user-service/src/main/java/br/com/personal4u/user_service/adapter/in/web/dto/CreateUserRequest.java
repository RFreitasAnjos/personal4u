package br.com.personal4u.user_service.adapter.in.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

import br.com.personal4u.user_service.domain.model.UserRole;

public record CreateUserRequest(
    @NotNull  UUID     id,
    @NotNull  UUID     tenantId,
    @NotBlank String   name,
    @NotBlank @Email String email,
    UserRole  role
) {}
