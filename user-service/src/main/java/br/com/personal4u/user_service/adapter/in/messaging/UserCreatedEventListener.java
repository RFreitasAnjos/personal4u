package br.com.personal4u.user_service.adapter.in.messaging;

import br.com.personal4u.user_service.application.dto.CreateUserCommand;
import br.com.personal4u.user_service.application.event.UserCreatedEvent;
import br.com.personal4u.user_service.application.port.in.CreateUserUseCase;
import br.com.personal4u.user_service.config.RabbitMqConfig;
import br.com.personal4u.user_service.domain.exception.EmailAlreadyExistsException;
import br.com.personal4u.user_service.domain.model.UserRole;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserCreatedEventListener {

  private final CreateUserUseCase createUserUseCase;

  @RabbitListener(queues = RabbitMqConfig.USER_CREATED_Q)
  public void onUserCreated(UserCreatedEvent event) {
    log.info("Received user.created | userId={}", event.userId());
    try {
      createUserUseCase.createUser(new CreateUserCommand(
          event.userId(),
          event.name(),
          event.email(),
          UserRole.valueOf(event.role())
      ));
      log.info("Profile created | userId={}", event.userId());
    } catch (EmailAlreadyExistsException e) {
      // Operacao idempotente — reentrega ou mensagem duplicada, ignorar
      log.warn("Profile already exists for userId={}, skipping", event.userId());
    }
  }
}
