package br.com.personal4u.auth_service.adapter.out.security;

import br.com.personal4u.auth_service.application.port.out.JwtProviderPort;
import br.com.personal4u.auth_service.domain.Credential;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@Component
public class JwtProviderAdapter implements JwtProviderPort {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration-minutes:15}")
    private int expirationMinutes;

    @Override
    public String generateToken(Credential credential) {
        var key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        var now = Instant.now();
        var exp = now.plus(expirationMinutes, ChronoUnit.MINUTES);

        return Jwts.builder()
                .subject(credential.getUserId().toString())
                .claim("email", credential.getEmail())
                .claim("role",  credential.getRole().name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(key)
                .compact();
    }
}
