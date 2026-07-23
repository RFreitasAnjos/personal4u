package main.java.br.com.personal4u.tenant_service.domain.exception;

public class CnpjsAlreadyExistsException extends RuntimeException {
  public CnpjsAlreadyExistsException(String cnpj) {
    super("CNPJ já cadastrado: " + cnpj);
  }
}
