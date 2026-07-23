# Guia Docker

## Comandos principais

```bash
# Na raiz do projeto (personal4u/)

# Primeira vez ou apos mudancas no codigo:
docker compose up --build

# Sem rebuild (imagens ja prontas):
docker compose up -d

# Ver logs de todos:
docker compose logs -f

# Ver logs de um servico:
docker compose logs -f api-gateway
docker compose logs -f auth-service
docker compose logs -f user-service

# Parar (mantem volumes = banco de dados preservado):
docker compose down

# Parar e limpar tudo (banco resetado):
docker compose down -v

# Status dos containers:
docker compose ps
docker ps -a --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"
```

## Subir apenas a infraestrutura (modo desenvolvimento local)

```bash
# Sobe apenas postgres-auth, postgres-user e rabbitmq
docker compose up postgres-auth postgres-user rabbitmq -d

# Aguardar todos ficarem healthy:
docker compose ps   # STATUS deve ser (healthy)
```

## Resolucao de problemas de porta

### Porta ja alocada
```bash
# Listar quem usa as portas da stack:
docker ps -a --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"

# Parar containers de outros projetos:
docker stop <nome-do-container>

# Via WSL — matar processo na porta:
fuser -k 8080/tcp 8081/tcp 5672/tcp 15672/tcp 2>/dev/null
```

### Ordem correta para reiniciar do zero
```bash
docker compose down
docker stop $(docker ps -aq) 2>/dev/null
docker volume prune -f
docker compose up --build
```

## Portas expostas

| Container | Porta interna | Porta host | URL |
|-----------|---------------|------------|-----|
| api-gateway | 3000 | 3000 | http://localhost:3000 |
| auth-service | 8080 | 8080 | http://localhost:8080 |
| user-service | 8081 | 8081 | http://localhost:8081 |
| postgres-auth | 5432 | 5433 | jdbc:postgresql://localhost:5433/auth_db |
| postgres-user | 5432 | 5434 | jdbc:postgresql://localhost:5434/user_db |
| rabbitmq | 5672 | 5672 | amqp://localhost:5672 |
| rabbitmq UI | 15672 | 15672 | http://localhost:15672 (admin/admin) |

## Estrutura dos Dockerfiles

### api-gateway (Node.js multi-stage)
```
Stage 1 deps:       node:22-alpine — npm ci
Stage 2 builder:    node:22-alpine — npm run build
Stage 3 production: node:22-alpine — npm ci --omit=dev + copy dist/
```

### auth-service / user-service (Spring Boot multi-stage)
```
Stage 1 builder: eclipse-temurin:21-jdk — mvnw package -DskipTests
Stage 2 runtime: eclipse-temurin:21-jre — copy *.jar
JVM flags: -XX:MaxRAMPercentage=75.0 -Djava.security.egd=file:/dev/./urandom
```

## Detalhes de saude (healthchecks)

```yaml
postgres:
  test: pg_isready -U postgres -d auth_db
  interval: 5s / timeout: 5s / retries: 10

rabbitmq:
  test: rabbitmq-diagnostics ping
  interval: 10s / timeout: 10s / retries: 10
```

auth-service e user-service dependem de postgres E rabbitmq estarem healthy.
api-gateway depende de auth-service e user-service.

## SPRING_DOCKER_COMPOSE_ENABLED=false

Os pom.xml incluem spring-boot-docker-compose (adicionado pelo Spring Initializr).
Essa dependencia tenta iniciar automaticamente o compose.yaml ao rodar a aplicacao.
Dentro de um container Docker, isso causaria erro (sem Docker daemon disponivel).
A variavel SPRING_DOCKER_COMPOSE_ENABLED=false desabilita esse comportamento.

## Volumes persistentes

```
postgres-auth-data  ? dados do banco auth_db
postgres-user-data  ? dados do banco user_db
rabbitmq-data       ? dados e filas do RabbitMQ
```

docker compose down NAO remove volumes.
docker compose down -v REMOVE volumes (banco resetado).
