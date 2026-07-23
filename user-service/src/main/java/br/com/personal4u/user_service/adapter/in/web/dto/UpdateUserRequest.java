package br.com.personal4u.user_service.adapter.in.web.dto;

import jakarta.validation.constraints.Size;
import java.util.List;

public record UpdateUserRequest(
    String name,
    String phone,
    String avatarUrl
) {}
