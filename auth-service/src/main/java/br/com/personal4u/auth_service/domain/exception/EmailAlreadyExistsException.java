package br.com.personal4u.auth_service.domain.exception;

public class EmailAlreadyExistsException extends RuntimeException {
    public EmailAlreadyExistsException(String email) {
        super("Email ja cadastrado: " + email);
    }
}
