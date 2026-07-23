package br.com.personal4u.auth_service.domain;

import java.time.LocalDateTime;
import java.util.UUID;

public class Credential {

  private final UUID userId;
  private final UUID tenantId;
  private final String email;
  private String passwordHash;
  private UserRole role;
  private boolean active;
  private final LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  public Credential(UUID userId, UUID tenantId, String email, String passwordHash, UserRole role) {
    if (userId == null)
      throw new IllegalArgumentException("UserId obrigatorio");
    if (tenantId == null)
      throw new IllegalArgumentException("TenantId obrigatorio");
    if (email == null || email.isBlank())
      throw new IllegalArgumentException("Email obrigatorio");
    if (passwordHash == null || passwordHash.isBlank())
      throw new IllegalArgumentException("Senha obrigatoria");

    this.userId = userId;
    this.tenantId = tenantId;
    this.email = email;
    this.passwordHash = passwordHash;
    this.role = role != null ? role : UserRole.USER;
    this.active = true;
    this.createdAt = LocalDateTime.now();
    this.updatedAt = LocalDateTime.now();
  }

  public void changePassword(String newHash) {
    if (newHash == null || newHash.isBlank())
      throw new IllegalArgumentException("Hash invalido");
    this.passwordHash = newHash;
    this.updatedAt = LocalDateTime.now();
  }

  public void deactivate() {
    this.active = false;
    this.updatedAt = LocalDateTime.now();
  }

  public UUID getUserId() {
    return userId;
  }

  public UUID getTenantId() {
    return tenantId;
  }

  public String getEmail() {
    return email;
  }

  public String getPasswordHash() {
    return passwordHash;
  }

  public UserRole getRole() {
    return role;
  }

  public boolean isActive() {
    return active;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public LocalDateTime getUpdatedAt() {
    return updatedAt;
  }
}
