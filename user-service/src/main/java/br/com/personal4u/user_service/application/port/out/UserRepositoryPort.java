package br.com.personal4u.user_service.application.port.out;

import java.util.Optional;
import java.util.UUID;

import br.com.personal4u.user_service.domain.model.User;

/** Porta de saída — implementada pelo adaptador de persistência. */
public interface UserRepositoryPort {
  User save(User user);
  Optional<User> findById(UUID id);
  Optional<User> findByEmail(String email);
  boolean existsByEmail(String email);
}
