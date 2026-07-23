# Stack de Tecnologias

## api-gateway

| Pacote | Versao | Uso |
|--------|--------|-----|
| @nestjs/common | ^11.0.1 | Core NestJS |
| @nestjs/core | ^11.0.1 | Core NestJS |
| @nestjs/platform-express | ^11.0.1 | Adapter HTTP |
| @nestjs/config | ^4.0.4 | Gerenciamento de configuracao |
| @nestjs/swagger | ^11.4.6 | Documentacao OpenAPI |
| @nestjs/throttler | ^6.5.0 | Rate limiting |
| @nestjs/passport | instalado | Autenticacao |
| @nestjs/jwt | instalado | JWT |
| @nestjs/axios | ^4.0.1 | HTTP Client (proxy) |
| passport-jwt | instalado | JWT strategy |
| nestjs-pino | ^4.6.1 | Logger estruturado |
| pino-http | ^11.0.0 | HTTP logging middleware |
| pino-pretty | ^13.1.3 | Formatacao dev (devDep) |
| helmet | ^8.3.0 | Seguranca de headers |
| compression | ^1.8.1 | Compressao de respostas |
| class-validator | ^0.15.1 | Validacao de DTOs |
| class-transformer | ^0.5.1 | Transformacao de DTOs |
| rxjs | ^7.8.1 | Reativo (Axios observable) |
| axios | instalado | HTTP Client subjacente |
| typescript | ^5.7.3 | Linguagem |

## auth-service / user-service

| Dependencia | Versao | Uso |
|------------|--------|-----|
| spring-boot-starter-webmvc | 4.0.7 | HTTP/REST |
| spring-boot-starter-data-jpa | 4.0.7 | ORM |
| spring-boot-starter-security | 4.0.7 | Autenticacao/autorizacao |
| spring-boot-starter-validation | 4.0.7 | Bean Validation |
| spring-boot-starter-amqp | 4.0.7 | RabbitMQ |
| spring-boot-starter-flyway | 4.0.7 | Migracoes DB |
| flyway-database-postgresql | 4.0.7 | Driver Flyway para PG |
| postgresql | runtime | Driver JDBC |
| springdoc-openapi-starter-webmvc-ui | 3.0.2 | Swagger |
| spring-boot-docker-compose | runtime | Dev: auto-start compose |
| lombok | optional | Reducao de boilerplate |
| jjwt-api | 0.12.6 | JWT API |
| jjwt-impl | 0.12.6 | JWT implementacao (runtime) |
| jjwt-jackson | 0.12.6 | JWT serializacao (runtime) |
| jackson-datatype-jsr310 | gerenciado | Suporte Java 8+ time no Jackson |

## Infraestrutura

| Componente | Versao | Uso |
|------------|--------|-----|
| Docker | 24+ | Containerizacao |
| Docker Compose | v2 | Orquestracao local |
| PostgreSQL | 17 | Banco relacional |
| RabbitMQ | 3 (management) | Mensageria AMQP |
| Node.js | 22 (Alpine) | Runtime api-gateway |
| Java | 21 (Eclipse Temurin) | Runtime servicos Java |
| Maven | wrapper (mvnw) | Build Java |

## Java 21 — features utilizadas

| Feature | Onde |
|---------|------|
| Records | DTOs, Commands, Results, Events |
| Virtual Threads | spring.threads.virtual.enabled=true |
| Text Blocks | (nao usado ainda) |
| Pattern Matching | (nao usado ainda) |
| Sealed Classes | (nao usado ainda) |

## Spring Boot 4 — notas importantes

- Usa Jakarta EE (jakarta.*) — nao javax.*
- Usa Jackson 3.x (tools.jackson.*) — nao com.fasterxml.jackson.*
- spring.jackson.serialization.write-dates-as-timestamps NAO existe mais
- spring-boot-starter-web ? spring-boot-starter-webmvc (renomeado)
- Suporte nativo a Virtual Threads (Java 21)
- spring-boot-docker-compose starter incluso por padrao
