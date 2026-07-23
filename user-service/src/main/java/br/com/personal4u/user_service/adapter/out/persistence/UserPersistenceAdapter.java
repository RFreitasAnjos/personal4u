package br.com.personal4u.user_service.adapter.out.persistence;

import br.com.personal4u.user_service.application.port.out.UserRepositoryPort;
import br.com.personal4u.user_service.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class UserPersistenceAdapter implements UserRepositoryPort {

  private final UserJpaRepository jpaRepository;

  @Override
  public User save(User user) {
    UserJpaEntity entity = toEntity(user);
    return toDomain(jpaRepository.save(entity));
  }

  @Override
  public Optional<User> findById(UUID id) {
    return jpaRepository.findById(id).map(this::toDomain);
  }

  @Override
  public Optional<User> findByEmail(String email) {
    return jpaRepository.findByEmail(email).map(this::toDomain);
  }

  @Override
  public boolean existsByEmail(String email) {
    return jpaRepository.existsByEmail(email);
  }

  // ?? Mappers ????????????????????????????????????????????????????????????????

  private UserJpaEntity toEntity(User user) {
    UserJpaEntity e = new UserJpaEntity();
    e.setId(user.getId());
    e.setTenantId(user.getTenantId());
    e.setName(user.getName());
    e.setEmail(user.getEmail());
    e.setPhone(user.getPhone());
    e.setAvatarUrl(user.getAvatarUrl());
    e.setAddresses(user.getAddresses());
    e.setRole(user.getRole());
    e.setActive(user.isActive());
    return e;
  }

  private User toDomain(UserJpaEntity e) {
    return User.reconstitute(
        e.getId(), e.getTenantId(), e.getName(), e.getEmail(),
        e.getPhone(), e.getAvatarUrl(), e.getAddresses(),
        e.getRole(), e.isActive(),
        e.getCreatedAt(), e.getUpdatedAt()
    );
  }
}
