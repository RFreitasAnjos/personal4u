package br.com.personal4u.auth_service.application.dto;

import java.util.UUID;

public record AuthResult(
    UUID   userId,
    String accessToken,
    String tokenType,
    long   expiresIn,
    String refreshToken
) {
    /** Sem refresh token — usado internamente quando nao precisa de rotacao. */
    public static AuthResult of(UUID userId, String accessToken) {
        return new AuthResult(userId, accessToken, "Bearer", 86400L, null);
    }

    /** Com refresh token — usado em login, register e refresh. */
    public static AuthResult of(UUID userId, String accessToken, String refreshToken) {
        return new AuthResult(userId, accessToken, "Bearer", 86400L, refreshToken);
    }
}
