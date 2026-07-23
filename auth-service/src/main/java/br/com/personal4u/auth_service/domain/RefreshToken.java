package br.com.personal4u.auth_service.domain;

import java.time.Instant;
import java.util.UUID;

public class RefreshToken {

    private final UUID    id;
    private final String  token;
    private final UUID    userId;
    private final String  email;
    private final Instant expiresAt;
    private boolean       revoked;

    public RefreshToken(UUID id, String token, UUID userId, String email, Instant expiresAt) {
        this.id        = id;
        this.token     = token;
        this.userId    = userId;
        this.email     = email;
        this.expiresAt = expiresAt;
        this.revoked   = false;
    }

    public boolean isValid() {
        return !revoked && Instant.now().isBefore(expiresAt);
    }

    public void revoke() {
        this.revoked = true;
    }

    // Getters

    public UUID    getId()        { return id; }
    public String  getToken()     { return token; }
    public UUID    getUserId()    { return userId; }
    public String  getEmail()     { return email; }
    public Instant getExpiresAt() { return expiresAt; }
    public boolean isRevoked()    { return revoked; }
}
