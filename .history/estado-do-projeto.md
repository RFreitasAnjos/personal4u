# Estado do Projeto — 2026-07-22

## Progresso geral

```
FASE 1  OK  Fundacao (Gateway)
FASE 2  OK  Configuracao centralizada
FASE 3  OK  Logger estruturado (pino)
FASE 4  OK  Exception handling global
FASE 5  OK  Rate limiting
FASE 6  OK  HTTP Client (proxy)
FASE 7  OK  Modulos de proxy (Auth + User)
FASE 8  OK  JWT Guard
FASE 9  OK  RabbitMQ (user.created event)
FASE 10 --  Redis (cache)
FASE 11 --  WebSocket
FASE 12 --  Observabilidade (OpenTelemetry)
FASE 13 OK  Docker / Docker Compose
FASE 14 --  Kubernetes
FASE 15 --  CI/CD
```

## Servicos existentes

| Servico | Stack | Porta | Estado |
|---------|-------|-------|--------|
| api-gateway | NestJS 11 + TypeScript 5.7 | 3000 | Producao-ready |
| auth-service | Spring Boot 4 + Java 21 | 8080 | Producao-ready |
| user-service | Spring Boot 4 + Java 21 | 8081 | Producao-ready |
| order-service | Spring Boot 4 | 8082 | Vazio (scaffold) |
| payment-service | Spring Boot 4 | -- | Vazio (scaffold) |
| notification-service | Spring Boot 4 | -- | Vazio (scaffold) |

## Infraestrutura

| Componente | Imagem | Porta local |
|------------|--------|-------------|
| postgres-auth | postgres:17 | 5433 |
| postgres-user | postgres:17 | 5434 |
| rabbitmq | rabbitmq:3-management | 5672 / 15672 |

## Testes validados (2026-07-22)

| Endpoint | Resultado |
|----------|-----------|
| GET /api (health) | 200 OK |
| GET /api/users/me sem token | 401 Unauthorized |
| POST /api/auth/register | 201 Created |
| POST /api/auth/register duplicado | 409 Conflict |
| POST /api/auth/register senha curta | 400 Bad Request |
| POST /api/auth/login | 200 OK |
| POST /api/auth/login senha errada | 401 Unauthorized |
| GET /api/users/me com token | 200 OK |
| PUT /api/users/me | 200 OK |
| POST /api/auth/change-password | 200 OK |
| POST /api/auth/login nova senha | 200 OK |
| DELETE /api/users/me | 204 No Content |
