package br.com.personal4u.auth_service.application.port.out;

import br.com.personal4u.auth_service.application.event.UserCreatedEvent;

public interface EventPublisherPort {
    void publishUserCreated(UserCreatedEvent event);
}
