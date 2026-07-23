package main.java.br.com.personal4u.tenant_service.domain.exception;

public class TenantNotFoundException extends RuntimeException {
  public TenantNotFoundException(String id) {
    super("Tenant não encontrado: " + id);
  }
}
