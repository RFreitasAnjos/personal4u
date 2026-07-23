# Fases Implementadas

## FASE 1 — Fundacao (api-gateway)

### O que foi feito
- NestJS 11 com TypeScript 5.7
- Sistema de Bootstrap modular com classes estaticas por responsabilidade
- Helmet (seguranca de headers HTTP)
- Compressao de respostas (compression)
- CORS habilitado
- ValidationPipe global (whitelist, forbidNonWhitelisted, transform)
- Swagger em /api/docs com BearerAuth
- Prefixo global /api

### Arquivos criados
- src/bootstrap/bootstrap.ts          ? orquestrador
- src/bootstrap/security.bootstrap.ts ? helmet
- src/bootstrap/cors.bootstrap.ts     ? CORS
- src/bootstrap/validation.bootstrap.ts ? ValidationPipe
- src/bootstrap/swagger.bootstrap.ts  ? Swagger

---

## FASE 2 — Configuracao Centralizada

### O que foi feito
- ApplicationConfigModule com @Global() — todos os Config Services disponíveis em qualquer modulo
- 7 config factories com registerAs(): app, cors, services, swagger, logger, throttler, http, jwt
- validateEnvironment() — app nao sobe sem variaveis obrigatorias
- Config Services: AppConfigService, CorsConfigService, etc.
- Todos os bootstraps consomem Config Services (zero valores fixos)
- Arquivos .env por ambiente: .env.development, .env.production, .env.test, .env.example
- NodeEnvironment enum

### Decisoes importantes
- @Global() no ApplicationConfigModule para evitar reimportacao em cada modulo
- ReturnType<typeof xxxConfig> em vez de ConfigType<T> (compatibilidade com isolatedModules)
- Sem process.env fora da camada de configuracao

---

## FASE 3 — Logger Estruturado

### O que foi feito
- nestjs-pino + pino-pretty
- LoggerBootstrap: app.useLogger(app.get(Logger)) — primeiro bootstrap a executar
- LoggerModule.forRootAsync() com LoggerConfigService
- LOGGER_LEVEL e LOGGER_PRETTY por ambiente
- LOGGER_PRETTY=true em dev (colorido), silent em test, warn em prod

---

## FASE 4 — Exception Handling Global

### O que foi feito
- HttpExceptionFilter: captura HttpException — loga em warn — retorna statusCode original
- GlobalExceptionFilter: captura tudo — loga em error — retorna sempre 500 sem expor detalhes
- ErrorResponse: { statusCode, error, message, timestamp, path }
- ExceptionBootstrap registra na ordem correta

### Decisao critica de ordem
Em NestJS, useGlobalFilters(f1, f2) armazena internamente como [f2, f1].
O ULTIMO registrado e verificado PRIMEIRO.
Portanto: registrar GlobalExceptionFilter PRIMEIRO, HttpExceptionFilter por ULTIMO.

```typescript
app.useGlobalFilters(
  new GlobalExceptionFilter(logger),  // primeiro = menor prioridade (fallback)
  new HttpExceptionFilter(logger),    // ultimo  = maior prioridade (especifico)
);
```

---

## FASE 5 — Rate Limiting

### O que foi feito
- @nestjs/throttler via APP_GUARD (necessario DI completo — ThrottlerStorage, Reflector)
- ThrottlerModule.forRootAsync() com ThrottlerConfigService
- THROTTLER_TTL e THROTTLER_LIMIT por ambiente
- ThrottlerBootstrap existe mas e no-op (guard registrado via modulo)
- @SkipThrottle() disponivel para rotas que precisam ignorar

### Por que APP_GUARD e nao app.useGlobalGuards()
ThrottlerGuard depende de ThrottlerStorage e Reflector que so existem no contexto DI do modulo.

---

## FASE 6 — HTTP Client

### O que foi feito
- @nestjs/axios + axios instalados
- HttpClientService com metodos: get, post, put, patch, delete
- ProxyRequestOptions: { headers, params } para repasse de Authorization
- handleError(): erros Axios ? HttpException com status original do microsservico
- HttpConfigService: HTTPCLIENT_TIMEOUT (5s default), HTTPCLIENT_MAX_REDIRECTS

---

## FASE 7 — Modulos de Proxy (Auth + User)

### O que foi feito
- AuthModule: POST /auth/register (public), POST /auth/login (public), POST /auth/change-password (JWT)
- UserModule: GET/PUT/DELETE /users/me (JWT), GET /users/:id (JWT)
- DTOs com class-validator para validar antes de encaminhar
- ServicesConfigService: authUrl e userUrl

### Contratos definidos para os microsservicos Java
auth-service expoe:   POST /auth/register, /auth/login, /auth/change-password
user-service expoe:   GET/PUT/DELETE /users/me, GET /users/{id}, POST /users (interno)

---

## FASE 8 — JWT Guard

### O que foi feito
- JwtStrategy (passport-jwt): valida Bearer token, popula req.user = { sub, email, role }
- JwtAuthGuard: APP_GUARD global com @Public() para rotas abertas
- @Public() aplicado em register e login
- @UseGuards(JwtAuthGuard) em UserController (nivel de controller)
- JWT_SECRET obrigatorio — app nao sobe sem

### Implementacao nos microsservicos Java
auth-service: JwtProviderAdapter (JJWT 0.12.6 — gera token)
user-service: JwtAuthFilter (OncePerRequestFilter — valida token)
auth-service: JwtAuthFilter (valida token em /auth/change-password)

---

## FASE 9 — RabbitMQ

### O que foi feito
- auth-service: EventPublisherPort ? RabbitMqEventPublisher (substitui chamada HTTP sync)
- Evento UserCreatedEvent: { eventId, userId, name, email, role, occurredAt }
- DefaultClassMapper bidirecional: UserCreatedEvent <-> "user.created"
- user-service: UserCreatedEventListener (@RabbitListener — idempotente)
- Exchange: personal4u.events (topic), Queue: user-service.user-created (durable)
- jackson-datatype-jsr310 adicionado em ambos os pom.xml
- rabbitObjectMapper() isolado: JavaTimeModule + FAIL_ON_UNKNOWN_PROPERTIES=false

### Decisao: async para registro, sync para todo o resto
register  ? async via RabbitMQ (eventual consistency — perfil criado em ~500ms)
login     ? sync HTTP
change-password ? sync HTTP (sem RabbitMQ — operacao auto-contida no auth-service)

---

## FASE 13 — Docker

### O que foi feito
- api-gateway/Dockerfile: multi-stage (deps ? builder ? production) node:22-alpine
- auth-service/Dockerfile: multi-stage (eclipse-temurin:21-jdk ? eclipse-temurin:21-jre)
- user-service/Dockerfile: idem auth-service
- .dockerignore em cada servico
- docker-compose.yml na raiz: todos os 6 containers + healthchecks
- SPRING_DATASOURCE_URL sobrescreve application.properties via convencao Spring Boot
- SPRING_DOCKER_COMPOSE_ENABLED=false desabilita starter em producao

### Variaveis de ambiente passadas via compose
Cada microsservico Java recebe: SPRING_DATASOURCE_URL, SPRING_DATASOURCE_USERNAME,
SPRING_DATASOURCE_PASSWORD, SPRING_RABBITMQ_HOST/USERNAME/PASSWORD, JWT_SECRET,
SPRING_DOCKER_COMPOSE_ENABLED
