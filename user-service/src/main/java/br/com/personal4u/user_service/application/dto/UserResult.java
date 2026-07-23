package br.com.personal4u.user_service.application.dto;

import br.com.personal4u.user_service.domain.model.Address;
import br.com.personal4u.user_service.domain.model.User;
import br.com.personal4u.user_service.domain.model.UserRole;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record UserResult(
    UUID id,
    UUID tenantId,
    String name,
    String email,
    String phone,
    String avatarUrl,
    List<Address> addresses,
    UserRole role,
    boolean active,
    LocalDateTime createdAt,
    LocalDateTime updatedAt) {
  public static UserResult from(User user) {
    return new UserResult(
        user.getId(),
        user.getTenantId(),
        user.getName(),
        user.getEmail(),
        user.getPhone(),
        user.getAvatarUrl(),
        user.getAddresses(),
        user.getRole(),
        user.isActive(),
        user.getCreatedAt(),
        user.getUpdatedAt());
  }
}
