package br.com.personal4u.auth_service.application.port.in;

import br.com.personal4u.auth_service.application.dto.ChangePasswordCommand;

public interface ChangePasswordUseCase {
    void changePassword(ChangePasswordCommand command);
}
