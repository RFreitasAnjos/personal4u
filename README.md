# personal4u

Plataforma pessoal baseada em microsservicos com API Gateway centralizado, autenticacao JWT e mensageria assincrona via RabbitMQ.

---

## Indice

- [Arquitetura](#arquitetura)
- [Servicos](#servicos)
- [Tecnologias](#tecnologias)
- [Pre-requisitos](#pre-requisitos)
- [Inicializacao](#inicializacao)
- [Testando a aplicacao](#testando-a-aplicacao)
- [Variaveis de ambiente](#variaveis-de-ambiente)
- [Estado do projeto](#estado-do-projeto)

---

## Arquitetura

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
                                   consome evento

    Bancos isolados (Database per Service):
    auth-service  --> PostgreSQL auth_db  (:5433)
    user-service  --> PostgreSQL user_db  (:5434)
```

### Padrao arquitetural — Hexagonal (Ports and Adapters)

Cada microsservico Java segue a arquitetura hexagonal:

```
adapter/in/web          -> Controllers (HTTP)
adapter/in/messaging    -> Event listeners (RabbitMQ)
application/port/in     -> Interfaces de casos de uso (driving ports)
application/port/out    -> Interfaces de repositorios e servicos (driven ports)
application/service     -> Implementacao dos casos de uso
adapter/out/persistence -> JPA (Spring Data)
adapter/out/messaging   -> Publicador de eventos (RabbitMQ)
adapter/out/security    -> Provedor JWT (JJWT)
domain/                 -> Entidades e excecoes de dominio (puro Java)
```

---

## Servicos

| Servico | Stack | Porta | Responsabilidade |
|---------|-------|-------|-----------------|
| `api-gateway` | NestJS 11 + TypeScript | 3000 | Proxy reverso, validacao JWT, rate limiting |
| `auth-service` | Spring Boot 4 + Java 21 | 8080 | Autenticacao, emissao de JWT, senhas |
| `user-service` | Spring Boot 4 + Java 21 | 8081 | Perfil do usuario |
| `postgres-auth` | PostgreSQL 17 | 5433 | Banco de credenciais |
| `postgres-user` | PostgreSQL 17 | 5434 | Banco de perfis |
| `rabbitmq` | RabbitMQ 3 | 5672 / 15672 | Mensageria assincrona |

Servicos planejados (ainda nao implementados):
- `order-service` :8082
- `payment-service`
- `notification-service`

---

## Tecnologias

### api-gateway
- NestJS 11 / TypeScript 5.7
- @nestjs/passport + passport-jwt (autenticacao)
- @nestjs/throttler (rate limiting)
- @nestjs/swagger (documentacao)
- nestjs-pino (logging estruturado)
- @nestjs/axios (HTTP client para proxy)
- Helmet + Compression

### auth-service / user-service
- Spring Boot 4.0.7 / Java 21
- Spring Security 7 (JWT stateless)
- Spring Data JPA + Flyway + PostgreSQL
- Spring AMQP (RabbitMQ)
- JJWT 0.12.6
- Lombok

### Infraestrutura
- Docker + Docker Compose
- RabbitMQ (TopicExchange `personal4u.events`)
- PostgreSQL 17 (banco por servico)

---

## Pre-requisitos

| Ferramenta | Versao minima |
|------------|--------------|
| Docker Desktop | 24+ |
| Node.js | 22+ |
| Java | 21+ |
| Maven | 3.9+ (ou usar `./mvnw`) |

---

## Inicializacao

### Opcao A — Local (recomendado para desenvolvimento)

**Passo 1 — Subir apenas a infraestrutura**

```bash
# Na raiz do projeto
docker compose up postgres-auth postgres-user rabbitmq -d

# Aguardar todos ficarem healthy
docker compose ps
```

**Passo 2 — auth-service**

```bash
cd auth-service
./mvnw spring-boot:run
# Pronto quando aparecer: "Started AuthServiceApplication"
```

**Passo 3 — user-service** (novo terminal)

```bash
cd user-service
./mvnw spring-boot:run
# Pronto quando aparecer: "Started UserServiceApplication"
```

**Passo 4 — api-gateway** (novo terminal)

```bash
cd api-gateway
npm install
npm run start:dev
# Pronto quando aparecer: "API Gateway iniciada em http://localhost:3000/api/docs"
```

---

### Opcao B — Tudo em container

```bash
# Na raiz do projeto (primeira vez: demora ~10min para compilar os JARs)
docker compose up --build

# Proximas vezes (sem rebuild):
docker compose up -d
```

**Parar tudo:**

```bash
docker compose down        # mantem os dados
docker compose down -v     # apaga os volumes (banco resetado)
```

---

## Testando a aplicacao

### Swagger UI

Apos subir todos os servicos:

- **Gateway** (todos os endpoints): http://localhost:3000/api/docs
- **auth-service** (direto): http://localhost:8080/swagger-ui.html
- **user-service** (direto): http://localhost:8081/swagger-ui.html
- **RabbitMQ Management**: http://localhost:15672 (admin / admin)

---

### Fluxo basico via curl

**1. Registrar usuario**

```bash
curl -X POST http://localhost:3000/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Joao Silva","email":"joao@email.com","password":"Senha@123"}'
```

Resposta `201`:
```json
{
  "userId": "...",
  "accessToken": "eyJhbGci...",
  "tokenType": "Bearer",
  "expiresIn": 86400
}
```

**2. Login**

```bash
curl -X POST http://localhost:3000/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"joao@email.com","password":"Senha@123"}'
```

**3. Buscar perfil autenticado**

```bash
curl http://localhost:3000/api/users/me \
  -H "Authorization: Bearer {accessToken}"
```

**4. Atualizar perfil**

```bash
curl -X PUT http://localhost:3000/api/users/me \
  -H "Authorization: Bearer {accessToken}" \
  -H "Content-Type: application/json" \
  -d '{"name":"Joao Atualizado","phone":"+55 11 99999-9999","bio":"Dev"}'
```

**5. Alterar senha**

```bash
curl -X POST http://localhost:3000/api/auth/change-password \
  -H "Authorization: Bearer {accessToken}" \
  -H "Content-Type: application/json" \
  -d '{"currentPassword":"Senha@123","newPassword":"NovaSenha@456"}'
```

**6. Rota protegida sem token (deve retornar 401)**

```bash
curl http://localhost:3000/api/users/me
```

---

### Verificar evento RabbitMQ

Apos o registro, acesse http://localhost:15672 -> Queues -> `user-service.user-created` para ver o evento `user.created` sendo processado pelo user-service.

---

## Variaveis de ambiente

### api-gateway (`src/environment/.env.development`)

| Variavel | Descricao | Padrao dev |
|----------|-----------|------------|
| `JWT_SECRET` | Segredo JWT (igual nos 3 servicos) | `dev-secret-...` |
| `JWT_EXPIRES_IN` | Expiracao do token | `1d` |
| `AUTH_SERVICE_URL` | URL do auth-service | `http://localhost:8080` |
| `USER_SERVICE_URL` | URL do user-service | `http://localhost:8081` |
| `LOGGER_LEVEL` | Nivel de log (debug/info/warn/error/silent) | `debug` |
| `LOGGER_PRETTY` | Log formatado no terminal | `true` |
| `SWAGGER_ENABLED` | Liga/desliga Swagger | `true` |
| `THROTTLER_LIMIT` | Max requisicoes por janela | `100` |

### auth-service / user-service (`application.properties`)

| Variavel | Descricao | Padrao dev |
|----------|-----------|------------|
| `JWT_SECRET` | Mesmo segredo do gateway | `dev-secret-...` |
| `RABBITMQ_HOST` | Host do RabbitMQ | `localhost` |
| `RABBITMQ_USER` | Usuario RabbitMQ | `admin` |
| `RABBITMQ_PASS` | Senha RabbitMQ | `admin` |
| `DB_USERNAME` | Usuario PostgreSQL | `postgres` |
| `DB_PASSWORD` | Senha PostgreSQL | `postgres` |

> **Importante:** `JWT_SECRET` deve ser identico no `api-gateway`, `auth-service` e `user-service`.

---

## Estado do projeto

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

### Rotas ativas

| Metodo | Rota | Auth | Descricao |
|--------|------|------|-----------|
| POST | `/api/auth/register` | Publica | Registro de novo usuario |
| POST | `/api/auth/login` | Publica | Autenticacao, retorna JWT |
| POST | `/api/auth/change-password` | JWT | Alterar senha |
| GET | `/api/users/me` | JWT | Perfil do usuario autenticado |
| PUT | `/api/users/me` | JWT | Atualizar perfil |
| DELETE | `/api/users/me` | JWT | Desativar conta |
| GET | `/api/users/:id` | JWT | Buscar usuario por ID |

### Topologia RabbitMQ

```
Exchange: personal4u.events (topic)
  routing key: user.created  -->  Queue: user-service.user-created
```
