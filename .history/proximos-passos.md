# Proximos Passos

## Fases pendentes

### FASE 10 — Redis (Cache)

Objetivo: cache de respostas frequentes para reduzir carga nos microsservicos.

Arquivos a criar:
- src/config/configuration/redis.config.ts (REDIS_HOST, REDIS_PORT, REDIS_TTL)
- src/config/services/redis-config.service.ts
- src/infrastructure/cache/cache.module.ts
- src/infrastructure/cache/cache.service.ts (get<T>, set, del, invalidateByPattern)

Pacotes: @nestjs/cache-manager, cache-manager-redis-yet

Uso no proxy:
- Cachear respostas de GET /users/:id (perfil publico)
- Invalidar cache no PUT /users/me

---

### FASE 11 — WebSocket

Objetivo: canal de comunicacao em tempo real (notificacoes push, status de pedidos).

Arquivos a criar:
- src/infrastructure/websocket/ws.gateway.ts (@WebSocketGateway)
- src/infrastructure/websocket/ws.module.ts
- src/infrastructure/websocket/ws.service.ts (broadcastToUser, broadcastToRoom)
- src/bootstrap/websocket.bootstrap.ts (stub existe, implementar)
- src/bootstrap/telemetry.bootstrap.ts (stub existe, implementar)

Pacotes: @nestjs/websockets, @nestjs/platform-socket.io

---

### FASE 12 — Observabilidade

Objetivo: metricas Prometheus + tracing distribuido OpenTelemetry.

Arquivos a criar:
- src/infrastructure/metrics/metrics.module.ts
- src/infrastructure/metrics/metrics.controller.ts (GET /metrics — Prometheus scrape)

Pacotes: @opentelemetry/sdk-node, prom-client

---

### FASE 14 — Kubernetes

Estrutura a criar:
- k8s/deployment.yaml (api-gateway, auth-service, user-service)
- k8s/service.yaml
- k8s/configmap.yaml
- k8s/secret.yaml
- k8s/hpa.yaml (autoscaling)
- k8s/ingress.yaml

---

### FASE 15 — CI/CD

Arquivo existente: .github/workflows/ci.yaml (quase vazio — apenas name: CI)

Jobs a implementar:
1. lint ? npm run lint / mvn checkstyle
2. test ? npm run test / mvn test
3. build ? docker build
4. push ? docker push (registry)
5. deploy ? kubectl apply

---

## Servicos a implementar

### order-service (:8082)
Ja tem scaffold Spring Boot 4. Endpoints esperados:
- GET  /orders          ? listar pedidos do usuario
- POST /orders          ? criar pedido
- GET  /orders/{id}     ? detalhe do pedido
- PUT  /orders/{id}     ? atualizar status
- DELETE /orders/{id}   ? cancelar

### Adicionar no api-gateway
- src/modules/order/order.controller.ts
- src/modules/order/order.service.ts
- Adicionar ORDER_SERVICE_URL (ja esta no .env.development)

### payment-service
Integracao com gateway de pagamento (Stripe, PagSeguro, etc.)

### notification-service
Consumidor de eventos. Envia emails, push notifications.
Eventos que poderia consumir: user.created, password.changed, order.placed

---

## Melhorias identificadas

### api-gateway
- Implementar refresh token (POST /auth/refresh)
- Adicionar X-User-Id header nas requisicoes para microsservicos
  (evitar que user-service revalide JWT — otimizacao)
- Rate limiting customizado por rota (ex: POST /auth/login: 5/min)
- Interceptor de correlacao de requests (correlation-id header)
- Timeout diferenciado por microsservico

### auth-service
- Refresh token com rotacao
- Revogacao de tokens (blacklist via Redis)
- Evento password.changed (para notification-service)
- Auditoria de logins (tabela de audit log)

### user-service
- Paginacao em GET /users (admin)
- Upload de avatar (S3 / MinIO)
- Soft-delete com retencao de 30 dias

### Infraestrutura
- Secrets via AWS Secrets Manager ou HashiCorp Vault
  (substituir JWT_SECRET hardcoded)
- JWKS endpoint para rotacao de chave JWT sem restart
- mTLS entre microsservicos (comunicacao interna segura)
