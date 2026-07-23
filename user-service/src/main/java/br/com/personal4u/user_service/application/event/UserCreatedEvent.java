package br.com.personal4u.user_service.application.event;

import java.time.LocalDateTime;
import java.util.UUID;

/** Mesmo shape do evento publicado pelo auth-service. */
public record UserCreatedEvent(
    UUID          eventId,
    UUID          userId,
    UUID          tenantId,
    String        name,
    String        email,
    String        role,
    LocalDateTime occurredAt
) {}
