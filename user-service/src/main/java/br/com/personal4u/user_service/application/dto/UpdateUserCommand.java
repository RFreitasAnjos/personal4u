package br.com.personal4u.user_service.application.dto;

import java.util.List;

import br.com.personal4u.user_service.domain.model.Address;

public record UpdateUserCommand(
    String name,
    String phone,
    String avatarUrl
) {}
