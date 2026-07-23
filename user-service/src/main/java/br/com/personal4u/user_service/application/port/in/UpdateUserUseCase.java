package br.com.personal4u.user_service.application.port.in;

import br.com.personal4u.user_service.application.dto.UpdateUserCommand;
import br.com.personal4u.user_service.application.dto.UserResult;

import java.util.UUID;

public interface UpdateUserUseCase {
  UserResult updateUser(UUID id, UpdateUserCommand command);
}
