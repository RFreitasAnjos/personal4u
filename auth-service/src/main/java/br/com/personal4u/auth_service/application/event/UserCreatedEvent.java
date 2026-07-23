package br.com.personal4u.auth_service.application.event;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserCreatedEvent(
    UUID          eventId,
    UUID          userId,
    String        name,
    String        email,
    String        role,
    LocalDateTime occurredAt
) {
    public static UserCreatedEvent of(UUID userId, String name, String email, String role) {
        return new UserCreatedEvent(UUID.randomUUID(), userId, name, email, role, LocalDateTime.now());
    }
}
