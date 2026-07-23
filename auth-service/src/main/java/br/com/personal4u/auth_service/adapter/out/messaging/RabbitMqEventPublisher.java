package br.com.personal4u.auth_service.adapter.out.messaging;

import br.com.personal4u.auth_service.application.event.UserCreatedEvent;
import br.com.personal4u.auth_service.application.port.out.EventPublisherPort;
import br.com.personal4u.auth_service.config.RabbitMqConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class RabbitMqEventPublisher implements EventPublisherPort {

    private final RabbitTemplate rabbitTemplate;

    @Override
    public void publishUserCreated(UserCreatedEvent event) {
        log.info("Publishing user.created | userId={} | eventId={}",
                event.userId(), event.eventId());

        rabbitTemplate.convertAndSend(
                RabbitMqConfig.EXCHANGE,
                RabbitMqConfig.USER_CREATED_KEY,
                event
        );
    }
}
