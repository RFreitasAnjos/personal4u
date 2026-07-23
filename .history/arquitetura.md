# Arquitetura do Projeto

## Visao geral

```
                        +------------------+
         Cliente        |   api-gateway    |  :3000
         ------->       |   (NestJS 11)    |
                        +--------+---------+
                                 |
               +-----------------+-----------------+
               |                                   |
    +----------v----------+           +------------v-----------+
    |    auth-service     |           |     user-service       |
    |  (Spring Boot 4)    |           |  (Spring Boot 4)       |
    |       :8080         |           |       :8081            |
    +----------+----------+           +------------------------+
               |                                   ^
               |     publica user.created          |
               +----> [RabbitMQ] -----------------+
                       (exchange: personal4u.events)
                       (queue: user-service.user-created)

    Bancos isolados (Database per Service):
    auth-service  --> PostgreSQL auth_db  (:5433)
    user-service  --> PostgreSQL user_db  (:5434)
```

## Padrao arquitetural — Hexagonal (Ports and Adapters)

### Estrutura de pacotes (Java)

```
adapter/
  in/
    web/               ? Controllers HTTP (@RestController)
    messaging/         ? Listeners RabbitMQ (@RabbitListener)
  out/
    persistence/       ? JPA Entity + Spring Data Repository + Adapter
    messaging/         ? Publicadores de eventos (RabbitTemplate)
    security/          ? JWT Provider (JJWT)
    http/              ? RestClient para chamadas entre servicos

application/
  port/
    in/                ? Interfaces de casos de uso (driving ports)
    out/               ? Interfaces de repositorios e ext. (driven ports)
  service/             ? Implementacoes dos casos de uso (@Service)
  dto/                 ? Records de entrada/saida da camada de aplicacao
  event/               ? Records de eventos de dominio

domain/
  model/               ? Entidades de dominio (pure Java, sem frameworks)
  exception/           ? Excecoes de dominio

config/                ? @Configuration, SecurityConfig, JwtFilter
```

### Estrutura do api-gateway (NestJS)

```
bootstrap/             ? Configuracao da aplicacao (classes estaticas)
common/
  filters/             ? HttpExceptionFilter, GlobalExceptionFilter
  guards/              ? JwtAuthGuard
  strategies/          ? JwtStrategy (passport-jwt)
  decorators/          ? @Public()
  interfaces/          ? ErrorResponse

config/
  configuration/       ? registerAs factories (app, cors, jwt, http, logger, throttler, services)
  services/            ? Config Services (AppConfigService, JwtConfigService, etc.)
  validation/          ? EnvironmentVariables (class-validator)
  constants/           ? NodeEnvironment enum

infrastructure/
  http/                ? HttpClientService (proxy Axios)

modules/
  auth/                ? AuthController + AuthService (proxy para auth-service)
  user/                ? UserController + UserService (proxy para user-service)
```

## Fluxo de dados por endpoint

### Registro
```
POST /api/auth/register (Gateway @Public)
  ? HttpClientService.post ? auth-service:8080/auth/register
      ? BCrypt.encode(password)
      ? Salva Credential
      ? RabbitMqEventPublisher.publishUserCreated
          ? Exchange personal4u.events
              ? Queue user-service.user-created
                  ? UserCreatedEventListener
                      ? createUserUseCase.createUser
                          ? Salva User no user_db
      ? retorna AuthResult { userId, accessToken, tokenType, expiresIn }
  ? Gateway retorna 201 + AuthResult
```

### Login
```
POST /api/auth/login (Gateway @Public)
  ? auth-service:8080/auth/login
      ? findByEmail ? BCrypt.matches
      ? jwtProvider.generateToken (JJWT HS256)
      ? AuthResult com JWT
  ? Gateway retorna 200 + AuthResult
```

### Endpoints autenticados
```
GET /api/users/me (Gateway JwtAuthGuard)
  ? JwtStrategy valida Bearer token (secretOrKey = JWT_SECRET)
  ? req.user = { sub: userId, email, role }
  ? HttpClientService.get ? user-service:8081/users/me
      ? JwtAuthFilter valida token
      ? principal.getUsername() = userId (UUID)
      ? getUserByIdUseCase.getUserById(UUID)
      ? UserResult (JSON)
  ? Gateway retorna 200 + UserResult
```

## Topologia RabbitMQ

```
Exchange: personal4u.events (type: topic, durable: true)
  Bindings:
    routing key "user.created" ? Queue "user-service.user-created" (durable)

Mensagem user.created:
{
  "eventId":    "uuid",
  "userId":     "uuid",
  "name":       "string",
  "email":      "string",
  "role":       "USER",
  "occurredAt": "ISO-8601"
}

__TypeId__ header: "user.created"   ? definido pelo DefaultClassMapper no auth-service
Mapeamento no consumer: "user.created" ? UserCreatedEvent.class local
```

## JWT

```
Algoritmo: HS256
Secret: compartilhado entre api-gateway, auth-service, user-service
Payload: { sub: userId, email, role, iat, exp }

auth-service:  gera via JJWT 0.12.6
api-gateway:   valida via passport-jwt
user-service:  valida via JwtAuthFilter + JJWT
```
