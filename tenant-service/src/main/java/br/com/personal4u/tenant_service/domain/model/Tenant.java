package main.java.br.com.personal4u.tenant_service.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidade de domínio — sem dependências de framework ou infraestrutura.
 */

public class Tenant {
  private final UUID tenantId;
  private String logoImg;
  private String name;
  private String CNPJ;
  private String businessName;
  private String phone;
  private String stateRegistration;
  private String address;
  private String email;
  private String plan;
  private final LocalDateTime createdAt;
  private LocalDateTime updatedAt;
  private boolean active;

  public Tenant(UUID tenantId, String logoImg, String name, String CNPJ, String businessName, String phone,
      String stateRegistration, String address, String email, String plan, LocalDateTime createdAt,
      LocalDateTime updatedAt, boolean active) {
    if (tenantId == null)
      throw new IllegalArgumentException("tenantId obrigatório");
    if (name == null || name.isBlank())
      throw new IllegalArgumentException("Nome obrigatório");
    if (CNPJ == null || CNPJ.isBlank())
      throw new IllegalArgumentException("CNPJ obrigatório");
    if (businessName == null || businessName.isBlank())
      throw new IllegalArgumentException("Razão Social obrigatória");
    if (email == null || email.isBlank())
      throw new IllegalArgumentException("Email obrigatório");
    if (plan == null || plan.isBlank())
      throw new IllegalArgumentException("Plano obrigatório");

    this.tenantId = tenantId;
    this.logoImg = logoImg;
    this.name = name;
    this.CNPJ = CNPJ;
    this.businessName = businessName;
    this.phone = phone;
    this.stateRegistration = stateRegistration;
    this.address = address;
    this.email = email;
    this.plan = plan;
    this.createdAt = LocalDateTime.now();
    this.updatedAt = LocalDateTime.now();
    this.active = true;
  }

  public void updateTenant(String logoImg, String name, String CNPJ, String businessName, String phone,
      String stateRegistration, String address, String email, String plan) {
    if (name != null && !name.isBlank())
      this.name = name;
    if (CNPJ != null && !CNPJ.isBlank())
      this.CNPJ = CNPJ;
    if (businessName != null && !businessName.isBlank())
      this.businessName = businessName;
    this.logoImg = logoImg;
    this.phone = phone;
    this.stateRegistration = stateRegistration;
    this.address = address;
    if (email != null && !email.isBlank())
      this.email = email;
    if (plan != null && !plan.isBlank())
      this.plan = plan;
    this.updatedAt = LocalDateTime.now();
  }

  // Getters

  public UUID getTenantId() {
    return tenantId;
  }

  public String getLogoImg() {
    return logoImg;
  }

  public String getName() {
    return name;
  }

  public String getCNPJ() {
    return CNPJ;
  }

  public String getBusinessName() {
    return businessName;
  }

  public String getPhone() {
    return phone;
  }

  public String getStateRegistration() {
    return stateRegistration;
  }

  public String getAddress() {
    return address;
  }

  public String getEmail() {
    return email;
  }

  public String getPlan() {
    return plan;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public LocalDateTime getUpdatedAt() {
    return updatedAt;
  }

  // Setters

  public void setLogoImg(String logoImg) {
    this.logoImg = logoImg;
  }

  public void setName(String name) {
    this.name = name;
  }

  public void setCNPJ(String CNPJ) {
    this.CNPJ = CNPJ;
  }

  public void setBusinessName(String businessName) {
    this.businessName = businessName;
  }

  public void setPhone(String phone) {
    this.phone = phone;
  }

  public void setStateRegistration(String stateRegistration) {
    this.stateRegistration = stateRegistration;
  }

  public void setAddress(String address) {
    this.address = address;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public void setPlan(String plan) {
    this.plan = plan;
  }

  public void setUpdatedAt(LocalDateTime updatedAt) {
    this.updatedAt = updatedAt;
  }
}
