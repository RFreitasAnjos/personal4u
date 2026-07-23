package br.com.personal4u.auth_service.application.port.in;

import br.com.personal4u.auth_service.application.dto.AuthResult;
import br.com.personal4u.auth_service.application.dto.LoginCommand;

public interface AuthenticateUseCase {
    AuthResult authenticate(LoginCommand command);
}
