package br.com.personal4u.user_service.domain.exception;

public class UserNotFoundException extends RuntimeException {
  public UserNotFoundException(String id) {
    super("Usuário não encontrado: " + id);
  }
}
