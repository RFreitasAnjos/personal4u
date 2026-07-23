# Contratos de API

## api-gateway (NestJS) — :3000

### Rotas publicas (sem autenticacao)

#### POST /api/auth/register
Request:
```json
{ "name": "string (required)", "email": "email (required)", "password": "string min:8 (required)" }
```
Response 201:
```json
{ "userId": "uuid", "accessToken": "jwt", "tokenType": "Bearer", "expiresIn": 86400 }
```
Errors: 400 (validacao), 409 (email ja existe)

#### POST /api/auth/login
Request:
```json
{ "email": "email (required)", "password": "string (required)" }
```
Response 200:
```json
{ "userId": "uuid", "accessToken": "jwt", "tokenType": "Bearer", "expiresIn": 86400 }
```
Errors: 400 (validacao), 401 (credenciais invalidas)

### Rotas autenticadas (Authorization: Bearer <token>)

#### POST /api/auth/change-password
Request:
```json
{ "currentPassword": "string (required)", "newPassword": "string min:8 (required)" }
```
Response 200: vazio
Errors: 400 (validacao), 401 (token invalido / senha atual errada)

#### GET /api/users/me
Response 200: UserResult (ver abaixo)
Errors: 401 (sem token), 404 (perfil nao criado ainda — RabbitMQ delay)

#### PUT /api/users/me
Request:
```json
{ "name": "string?", "phone": "string?", "avatarUrl": "url?", "bio": "string max:300?" }
```
Response 200: UserResult
Errors: 400 (validacao), 401, 404

#### DELETE /api/users/me
Response 204: vazio (conta desativada — active=false)
Errors: 401, 404

#### GET /api/users/:id
Response 200: UserResult
Errors: 401, 404

### UserResult
```json
{
  "id":        "uuid",
  "name":      "string",
  "email":     "string",
  "phone":     "string | null",
  "avatarUrl": "string | null",
  "bio":       "string | null",
  "role":      "USER | ADMIN | MODERATOR",
  "active":    "boolean",
  "createdAt": "ISO-8601",
  "updatedAt": "ISO-8601"
}
```

### ErrorResponse (padrao para todos os erros)
```json
{
  "statusCode": 400,
  "error":      "BadRequestException",
  "message":    "string | string[]",
  "timestamp":  "ISO-8601",
  "path":       "/api/users/me"
}
```

---

## auth-service (Spring Boot) — :8080

### POST /auth/register
Request: RegisterRequest { name, email, password }
Response 201: AuthResult { userId, accessToken, tokenType, expiresIn }

### POST /auth/login
Request: LoginRequest { email, password }
Response 200: AuthResult

### POST /auth/change-password
Header: Authorization: Bearer <token>
Request: ChangePasswordRequest { currentPassword, newPassword }
Response 204: vazio

### Swagger: http://localhost:8080/swagger-ui.html

---

## user-service (Spring Boot) — :8081

### POST /users (chamada interna do auth-service)
Request: CreateUserRequest { id, name, email, role }
Response 201: UserResult

### GET /users/me
Header: Authorization: Bearer <token>
Response 200: UserResult

### PUT /users/me
Header: Authorization: Bearer <token>
Request: UpdateUserRequest { name?, phone?, avatarUrl?, bio? }
Response 200: UserResult

### DELETE /users/me
Header: Authorization: Bearer <token>
Response 204: vazio

### GET /users/{id}
Header: Authorization: Bearer <token>
Response 200: UserResult

### Swagger: http://localhost:8081/swagger-ui.html

---

## Evento RabbitMQ: user.created

Publicado por: auth-service apos registro
Consumido por: user-service para criar perfil

```json
{
  "eventId":    "uuid",
  "userId":     "uuid",
  "name":       "string",
  "email":      "string",
  "role":       "USER",
  "occurredAt": "ISO-8601"
}
```

Exchange: personal4u.events (topic)
Routing key: user.created
Queue: user-service.user-created (durable)
__TypeId__ header: "user.created"
