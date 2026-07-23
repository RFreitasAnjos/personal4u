package br.com.personal4u.user_service.domain.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Entidade de domínio — sem dependências de framework ou infraestrutura.
 * A senha NÃO é armazenada aqui; é responsabilidade do auth-service.
 */
public class User {

  private final UUID id;
  private final UUID tenantId;
  private String avatarUrl;
  private String name;
  private final String email;
  private String phone;
  private List<Address> address;
  private UserRole role;
  private boolean active;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  public User(UUID id, UUID tenantId, String name, String email, UserRole role) {
    if (tenantId == null)
      throw new IllegalArgumentException("TenantId obrigatório");
    if (name == null || name.isBlank())
      throw new IllegalArgumentException("Nome obrigatório");
    if (email == null || email.isBlank())
      throw new IllegalArgumentException("Email obrigatório");
    if (role == null)
      throw new IllegalArgumentException("Role obrigatório");
    if (phone != null && !phone.matches("\\+?[0-9\\- ]+"))
      throw new IllegalArgumentException("Telefone inválido");

    this.id = id;
    this.tenantId = tenantId;
    this.name = name;
    this.email = email;
    this.role = role != null ? role : UserRole.USER;
    this.active = true;
    this.createdAt = LocalDateTime.now();
    this.updatedAt = LocalDateTime.now();
  }

  // ?? Domain behaviours ??????????????????????????????????????????????????????

  public void updateProfile(String name, String phone, String avatarUrl, List<Address> address) {
    if (name != null && !name.isBlank())
      this.name = name;
    this.phone = phone;
    this.avatarUrl = avatarUrl;
    this.address = address;
    this.updatedAt = LocalDateTime.now();
  }

  public void deactivate() {
    this.active = false;
    this.updatedAt = LocalDateTime.now();
  }

  public void activate() {
    this.active = true;
    this.updatedAt = LocalDateTime.now();
  }

  public void promoteToAdmin() {
    this.role = UserRole.ADMIN;
    this.updatedAt = LocalDateTime.now();
  }

  /**
   * Reconstitui a entidade a partir dos dados de persistência.
   * Não aciona as regras de criação e não altera timestamps.
   */
  public static User reconstitute(
      UUID id, UUID tenantId, String name, String email,
      String phone, String avatarUrl, List<Address> address,
      UserRole role, boolean active,
      LocalDateTime createdAt, LocalDateTime updatedAt) {
    User user = new User(id, tenantId, name, email, role);
    user.phone = phone;
    user.avatarUrl = avatarUrl;
    user.address = address;
    user.active = active;
    user.createdAt = createdAt;
    user.updatedAt = updatedAt;
    return user;
  }

  // Getters

  public UUID getId() {
    return id;
  }

  public UUID getTenantId() {
    return tenantId;
  }

  public String getName() {
    return name;
  }

  public String getEmail() {
    return email;
  }

  public String getPhone() {
    return phone;
  }

  public String getAvatarUrl() {
    return avatarUrl;
  }

  public List<Address> getAddresses() {
    return address;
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
