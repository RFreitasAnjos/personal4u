package br.com.personal4u.user_service.application.port.in;

import br.com.personal4u.user_service.application.dto.CreateUserCommand;
import br.com.personal4u.user_service.application.dto.UserResult;

public interface CreateUserUseCase {
  UserResult createUser(CreateUserCommand command);
}
