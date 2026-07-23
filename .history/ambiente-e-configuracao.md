# Ambiente e Configuracao

## Variaveis de ambiente — api-gateway

Arquivo: src/environment/.env.development

| Variavel | Tipo | Padrao dev | Obrigatoria | Descricao |
|----------|------|-----------|-------------|-----------|
| PORT | number | 3000 | nao | Porta do servidor |
| NODE_ENV | enum | development | nao | development / production / test |
| API_PREFIX | string | api | nao | Prefixo global de rotas |
| APP_NAME | string | API Gateway | nao | Nome da aplicacao |
| JWT_SECRET | string | — | SIM | Segredo JWT (min 32 chars) |
| JWT_EXPIRES_IN | string | 1d | nao | Expiracao do token |
| SWAGGER_ENABLED | boolean | true | nao | Liga/desliga Swagger |
| SWAGGER_TITLE | string | API Gateway | nao | Titulo do Swagger |
| SWAGGER_PATH | string | api/docs | nao | Path do Swagger |
| CORS_ORIGINS | string | * | nao | Origens permitidas (virgula) |
| CORS_CREDENTIALS | boolean | true | nao | Allow-Credentials |
| LOGGER_LEVEL | enum | debug (dev) | nao | debug/info/warn/error/silent |
| LOGGER_PRETTY | boolean | true (dev) | nao | Formato legivel no terminal |
| THROTTLER_TTL | number | 60 | nao | Janela em segundos |
| THROTTLER_LIMIT | number | 100 (dev) | nao | Max requisicoes por janela |
| HTTPCLIENT_TIMEOUT | number | 5000 | nao | Timeout em ms |
| HTTPCLIENT_MAX_REDIRECTS | number | 3 | nao | Max redirecionamentos |
| AUTH_SERVICE_URL | url | http://localhost:8080 | SIM | URL do auth-service |
| USER_SERVICE_URL | url | http://localhost:8081 | SIM | URL do user-service |
| ORDER_SERVICE_URL | url | http://order-service:8082 | SIM | URL do order-service |

## Variaveis de ambiente — auth-service / user-service

Arquivo: src/main/resources/application.properties

| Variavel OS | Propriedade Spring | Padrao | Descricao |
|------------|-------------------|--------|-----------|
| JWT_SECRET | jwt.secret | default-secret-... | Segredo JWT |
| RABBITMQ_HOST | spring.rabbitmq.host | localhost | Host do RabbitMQ |
| RABBITMQ_USER | spring.rabbitmq.username | admin | Usuario RabbitMQ |
| RABBITMQ_PASS | spring.rabbitmq.password | admin | Senha RabbitMQ |
| DB_USERNAME | spring.datasource.username | postgres | Usuario PostgreSQL |
| DB_PASSWORD | spring.datasource.password | postgres | Senha PostgreSQL |
| SPRING_DATASOURCE_URL | spring.datasource.url | localhost:5433/auth_db | URL JDBC |
| SPRING_DOCKER_COMPOSE_ENABLED | spring.docker.compose.enabled | true | Desabilitar em Docker |

## Arquivos de ambiente por contexto

```
api-gateway/src/environment/
  .env               ? vazio (nao commitar)
  .env.development   ? valores de desenvolvimento (commitar SEM segredos reais)
  .env.production    ? valores de producao (nao commitar segredos)
  .env.test          ? LOGGER_LEVEL=silent, THROTTLER_LIMIT=1000
  .env.example       ? template para novos devs (commitar sempre)
```

## Valores por ambiente (api-gateway)

| Variavel | dev | prod | test |
|----------|-----|------|------|
| LOGGER_LEVEL | debug | warn | silent |
| LOGGER_PRETTY | true | false | false |
| SWAGGER_ENABLED | true | true | false |
| THROTTLER_LIMIT | 100 | 30 | 1000 |
| CORS_ORIGINS | localhost:4200,3001 | app.personal4u.com.br | * |

## Regra critica: JWT_SECRET

O JWT_SECRET DEVE ser identico nos 3 servicos:
- api-gateway (valida token)
- auth-service (gera e valida token)
- user-service (valida token)

Se forem diferentes, o Gateway aceitara um token que o microsservico rejeita.

## Verificar variaveis nos containers

```bash
docker exec personal4u-auth-service env | grep JWT
docker exec personal4u-api-gateway env | grep JWT
docker exec personal4u-user-service env | grep JWT
```

## Spring Boot 4 — convencao de variaveis de ambiente

Spring Boot 4 mapeia automaticamente variaveis de ambiente para propriedades:
SPRING_DATASOURCE_URL   ? spring.datasource.url
SPRING_RABBITMQ_HOST    ? spring.rabbitmq.host
SPRING_RABBITMQ_USERNAME ? spring.rabbitmq.username

Isso permite sobrescrever application.properties sem alterar o arquivo.
