package br.com.personal4u.user_service.application.service;

import br.com.personal4u.user_service.application.dto.CreateUserCommand;
import br.com.personal4u.user_service.application.dto.UpdateUserCommand;
import br.com.personal4u.user_service.application.dto.UserResult;
import br.com.personal4u.user_service.application.port.in.CreateUserUseCase;
import br.com.personal4u.user_service.application.port.in.DeleteUserUseCase;
import br.com.personal4u.user_service.application.port.in.GetUserByIdUseCase;
import br.com.personal4u.user_service.application.port.in.UpdateUserUseCase;
import br.com.personal4u.user_service.application.port.out.UserRepositoryPort;
import br.com.personal4u.user_service.domain.exception.EmailAlreadyExistsException;
import br.com.personal4u.user_service.domain.exception.UserNotFoundException;
import br.com.personal4u.user_service.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserApplicationService
    implements CreateUserUseCase, GetUserByIdUseCase, UpdateUserUseCase, DeleteUserUseCase {

  private final UserRepositoryPort repository;

  @Override
  @Transactional
  public UserResult createUser(CreateUserCommand command) {
    if (repository.existsByEmail(command.email())) {
      throw new EmailAlreadyExistsException(command.email());
    }
    User user = new User(command.id(), command.tenantId(), command.name(), command.email(), command.role());
    return UserResult.from(repository.save(user));
  }

  @Override
  @Transactional(readOnly = true)
  public UserResult getUserById(UUID id) {
    return repository.findById(id)
        .map(UserResult::from)
        .orElseThrow(() -> new UserNotFoundException(id.toString()));
  }

  @Override
  @Transactional
  public UserResult updateUser(UUID id, UpdateUserCommand command) {
    User user = repository.findById(id)
        .orElseThrow(() -> new UserNotFoundException(id.toString()));
    user.updateProfile(command.name(), command.phone(), command.avatarUrl(), command.addresses());
    return UserResult.from(repository.save(user));
  }

  @Override
  @Transactional
  public void deleteUser(UUID id) {
    User user = repository.findById(id)
        .orElseThrow(() -> new UserNotFoundException(id.toString()));
    user.deactivate();
    repository.save(user);
  }
}
