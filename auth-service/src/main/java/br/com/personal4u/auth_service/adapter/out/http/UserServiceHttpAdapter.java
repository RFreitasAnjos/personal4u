package br.com.personal4u.auth_service.adapter.out.http;

import br.com.personal4u.auth_service.application.port.out.UserServicePort;
import br.com.personal4u.auth_service.domain.UserRole;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.UUID;

/**
 * Adaptador HTTP para o user-service.
 * Substituido por RabbitMqEventPublisher na Fase 9 (messaging assincrono).
 * Mantido como referencia para uso pontual.
 */
@Slf4j
public class UserServiceHttpAdapter implements UserServicePort {

    private final RestClient restClient;

    public UserServiceHttpAdapter(@Value("${services.user-service.url:http://localhost:8081}") String userServiceUrl) {
        this.restClient = RestClient.builder().baseUrl(userServiceUrl).build();
    }

    @Override
    public void createUserProfile(UUID userId, String name, String email, UserRole role) {
        try {
            restClient.post()
                    .uri("/users")
                    .body(Map.of("id", userId, "name", name, "email", email, "role", role.name()))
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception ex) {
            log.error("Falha ao criar perfil no user-service userId={}: {}", userId, ex.getMessage());
            throw new RuntimeException("Nao foi possivel criar o perfil do usuario", ex);
        }
    }
}
