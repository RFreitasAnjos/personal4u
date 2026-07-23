# Decisoes Tecnicas

## DEC-01 — @Global() no ApplicationConfigModule

**Decisao:** Marcar ApplicationConfigModule com @Global()
**Motivo:** Sem isso, cada novo modulo (HttpClientModule, MessagingModule, CacheModule)
precisaria importar ApplicationConfigModule explicitamente.
Com @Global(), todos os Config Services ficam disponíveis em qualquer modulo sem reimportacao.
**Trade-off:** Aumenta o acoplamento implicito, mas e padrao aceito para configuracao.

---

## DEC-02 — Config Services separados por dominio

**Decisao:** AppConfigService, CorsConfigService, JwtConfigService, etc.
**Motivo:** Os modulos nao dependem diretamente do ConfigService do @nestjs/config.
Se a biblioteca mudar (ex: migrar para AWS Secrets Manager), apenas o ApplicationConfigModule
e alterado. Os consumidores continuam usando os mesmos Config Services.

---

## DEC-03 — Bootstrap com classes estaticas

**Decisao:** SecurityBootstrap.configure(app), CorsBootstrap.configure(app), etc.
**Motivo:** Organizacao por responsabilidade. Cada bootstrap e autonomo e testavel.
A ordem de inicializacao fica explicita no orquestrador bootstrap.ts.

**Ordem correta:**
1. LoggerBootstrap      ? substitui o logger antes de tudo
2. ExceptionBootstrap   ? ativa filtros globais
3. ThrottlerBootstrap   ? no-op (guard via APP_GUARD)
4. SecurityBootstrap    ? helmet
5. compression
6. CorsBootstrap
7. setGlobalPrefix
8. ValidationBootstrap
9. SwaggerBootstrap

---

## DEC-04 — useGlobalFilters: ordem dos filtros

**Decisao:** GlobalExceptionFilter primeiro, HttpExceptionFilter por ultimo
**Motivo:** Em NestJS, o ultimo registrado tem MAIOR prioridade (Array.find em array invertido).
Portanto HttpExceptionFilter (especifico para HttpException) deve ser registrado por ULTIMO
para ser verificado PRIMEIRO.

---

## DEC-05 — ThrottlerGuard via APP_GUARD, nao via bootstrap

**Decisao:** { provide: APP_GUARD, useClass: ThrottlerGuard } no AppModule
**Motivo:** ThrottlerGuard depende de ThrottlerStorage e Reflector — servicos do proprio modulo.
app.useGlobalGuards(new ThrottlerGuard(...)) exigiria injecao manual.
APP_GUARD delega a criacao ao container DI do NestJS.
**Consequencia:** ThrottlerBootstrap existe mas e no-op (documentacao apenas).

---

## DEC-06 — Database per Service

**Decisao:** auth-service tem auth_db, user-service tem user_db
**Motivo:** Principio de microsservicos. Cada servico e responsavel pelo seu dado.
Evita acoplamento de schema. Permite escalar independentemente.
**Implementacao:** Dois containers PostgreSQL separados (postgres-auth :5433, postgres-user :5434)

---

## DEC-07 — Registro assincrono via RabbitMQ

**Decisao:** auth-service publica user.created, user-service consome e cria perfil
**Motivo:** Desacopla os servicos. Se user-service estiver fora, o evento fica na fila
e e processado quando voltar. auth-service nao depende de user-service estar disponivel.
**Trade-off:** Eventual consistency — o perfil pode nao estar disponivel imediatamente apos o registro (~500ms).
**Alternativa rejeitada:** Chamada HTTP sincrona — cria acoplamento e ponto de falha.

---

## DEC-08 — change-password NAO usa RabbitMQ

**Decisao:** change-password e sincrono (HTTP direto)
**Motivo:** Operacao auto-contida no auth-service. Nao cria dados em outro servico.
O usuario espera confirmacao imediata. Consistencia imediata e necessaria.
RabbitMQ seria util APENAS para notificacoes futuras (ex: "sua senha foi alterada").

---

## DEC-09 — JWT compartilhado entre servicos

**Decisao:** Mesmo JWT_SECRET em api-gateway, auth-service e user-service
**Motivo:** api-gateway valida o token antes de encaminhar. user-service tambem valida
(defense in depth — nao confia cegamente no gateway).
**Risco:** Rotacao de segredo afeta todos os servicos simultaneamente.
**Mitigacao futura:** JWKS endpoint ou vault centralizado.

---

## DEC-10 — Arquitetura Hexagonal nos servicos Java

**Decisao:** Ports & Adapters em auth-service e user-service
**Motivo:** Desacoplamento entre logica de negocio e infraestrutura.
O domain/model/User.java nao tem anotacoes JPA, Spring ou qualquer framework.
Substituir JPA por outro ORM ou adicionar CQRS nao afeta a logica de aplicacao.
**Regra:** domain/ ? zero dependencias externas. application/ ? zero framework. adapter/ ? framework ok.

---

## DEC-11 — User.reconstitute() como factory estatica

**Decisao:** Adicionar metodo estatico de reconstituicao ao inves de usar o construtor normal
**Motivo:** O construtor aplica logica de negocio (validacoes, timestamps = now()).
Ao reconstruir do banco, queremos restaurar o estado exato sem efeitos colaterais.
**Regra geral:** Use o construtor para CRIAR, use reconstitute() para RESTAURAR.

---

## DEC-12 — DefaultClassMapper bidirecional para RabbitMQ

**Decisao:** Mesmo classMapper define o mapeamento tanto no produtor quanto no consumer
**Motivo:** Evita o __TypeId__ com FQCN da classe Java (que nao existe no classpath do consumer).
O mapeamento "user.created" ? UserCreatedEvent funciona em ambas as direcoes:
- Produtor: serializa UserCreatedEvent ? define __TypeId__ = "user.created"
- Consumer: le __TypeId__ = "user.created" ? deserializa como UserCreatedEvent local

---

## DEC-13 — ProxyRequestOptions para repasse de headers

**Decisao:** interface ProxyRequestOptions { headers?, params? } no HttpClientService
**Motivo:** O gateway precisa encaminhar o Authorization header para os microsservicos.
Os microsservicos usam esse header para validar o JWT e identificar o usuario.
Nao usar @Req() no controller para extrair todos os headers — apenas os necessarios.
