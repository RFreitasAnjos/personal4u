# Bugs Corrigidos e Licoes Aprendidas

## BUG-01 — docker-compose.yml com caracteres Unicode
**Sintoma:** `yaml: offset 17: invalid leading UTF-8 octet`
**Causa:** Caracteres de box-drawing (?, —, ?) colados em comentarios com encoding errado
**Fix:** Reescrever o arquivo usando apenas ASCII nos comentarios
**Licao:** Nunca usar caracteres especiais (acentos, ?, ?) em arquivos lidos por
ferramentas CLI (yaml, properties, xml). Aplica-se tambem ao Maven application.properties.

---

## BUG-02 — MalformedInputException no Maven (application.properties)
**Sintoma:** `filtering application.properties failed with MalformedInputException`
**Causa:** Comentarios com caracteres acentuados (ã, ç, é) salvos com encoding errado
**Fix:** Usar apenas ASCII nos comentarios dos arquivos .properties
**Fix alternativo:** Adicionar ao pom.xml:
```xml
<properties>
  <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
</properties>
```

---

## BUG-03 — Exception filter order (todos os erros retornavam 500)
**Sintoma:** 401, 409, 400 todos chegavam ao cliente como 500
**Causa:** Em NestJS, useGlobalFilters(f1, f2) armazena internamente como [f2, f1].
O ULTIMO registrado e verificado PRIMEIRO pelo Array.find().
GlobalExceptionFilter (@Catch() — universal) estava registrado por ultimo,
portanto tinha maior prioridade e capturava tudo.
**Fix:**
```typescript
// ERRADO (GlobalExceptionFilter captura tudo antes de HttpExceptionFilter):
app.useGlobalFilters(
  new HttpExceptionFilter(logger),
  new GlobalExceptionFilter(logger),
);

// CORRETO:
app.useGlobalFilters(
  new GlobalExceptionFilter(logger),   // primeiro = menor prioridade
  new HttpExceptionFilter(logger),     // ultimo = maior prioridade
);
```

---

## BUG-04 — RabbitMQ: __TypeId__ com FQCN da classe Java
**Sintoma:** user-service nao processava evento user.created
**Logs:** `The class 'br.com.personal4u.auth_service.application.event.UserCreatedEvent'
is not in the trusted packages`
**Causa:** Jackson2JsonMessageConverter por padrao define __TypeId__ = FQCN da classe.
O consumer tentava deserializar usando esse FQCN que nao existe no classpath do user-service.
**Fix:** Adicionar DefaultClassMapper bidirecional no auth-service:
```java
DefaultClassMapper mapper = new DefaultClassMapper();
mapper.setIdClassMapping(Map.of(USER_CREATED_KEY, UserCreatedEvent.class));
converter.setClassMapper(authClassMapper);
```
Assim __TypeId__ = "user.created" (a chave do mapa), nao o FQCN.
O user-service usa o mesmo mapeamento no consumer para resolver a classe local.

---

## BUG-05 — spring.jackson.serialization.write-dates-as-timestamps invalido
**Sintoma:** `No enum constant tools.jackson.databind.SerializationFeature.write-dates-as-timestamps`
**Causa:** Spring Boot 4 usa Jackson 3.x (tools.jackson.*). O enum SerializationFeature
nessa versao nao tem a constante write-dates-as-timestamps.
**Fix:** Remover a propriedade dos application.properties.
A configuracao de datas e feita no rabbitObjectMapper() bean customizado (via JavaTimeModule).

---

## BUG-06 — UserPersistenceAdapter.toDomain() corrompendo updatedAt
**Sintoma:** updatedAt era sempre a hora atual ao ler do banco
**Causa:** O metodo chamava updateProfile() para reconstruir a entidade.
updateProfile() tem o efeito colateral de setar updatedAt = LocalDateTime.now().
**Fix:** Criar metodo User.reconstitute() — factory estatica que restaura o estado
sem acionar logica de negocio:
```java
public static User reconstitute(UUID id, String name, String email,
    String phone, String avatarUrl, String bio, UserRole role, boolean active,
    LocalDateTime createdAt, LocalDateTime updatedAt) {
  User user      = new User(id, name, email, role);
  user.phone     = phone;
  user.avatarUrl = avatarUrl;
  user.bio       = bio;
  user.active    = active;
  user.createdAt = createdAt;
  user.updatedAt = updatedAt;
  return user;
}
```
Remover `final` de `createdAt` para permitir atribuicao fora do construtor.

---

## BUG-07 — Porta 8080/8081/5672 already allocated
**Sintoma:** `Bind for 0.0.0.0:8080 failed: port is already allocated`
**Causa:** Containers de outro projeto (rabbitmq-playground) rodando ha 29h com as mesmas portas
**Fix:** `docker stop rabbitmq rabbitmq-playground-notifications-1 rabbitmq-playground-java-app-1`
**Diagnostico:** `docker ps -a --format 'table {{.Names}}\t{{.Status}}\t{{.Ports}}'`

---

## BUG-08 — docker-compose.yml com conteudo duplicado
**Sintoma:** `yaml: offset X: invalid leading UTF-8 octet`
**Causa:** Ao corrigir o encoding, o arquivo acabou com dois blocos services: + volumes:
**Fix:** Truncar o arquivo na linha 144 e reescrever via Node.js:
```javascript
fs.writeFileSync(path, lines.join('\n'), 'utf8');
```

---

## BUG-09 — ConfigType<T> incompativel com isolatedModules
**Sintoma:** `A type referenced in a decorated signature must be imported with 'import type'`
**Causa:** ConfigType<typeof xxxConfig> e um tipo generico. Com isolatedModules + emitDecoratorMetadata,
TypeScript nao consegue emitir metadata para tipos genericos importados.
**Fix:** Usar ReturnType<typeof xxxConfig> em vez de ConfigType<T>.
Funciona pois xxxConfig ja e importado como VALUE (para @Inject(xxxConfig.KEY)).

---

## BUG-10 — AppController.getHello() retornava 500 sem token
**Sintoma:** GET /api retornava 500
**Causa:** JwtAuthGuard (APP_GUARD) exigia token em todas as rotas.
AppController.getHello() nao tinha @Public().
**Fix:** Adicionar @Public() e @SkipThrottle() no endpoint de health check.

---

## BUG-11 — user-service compose.yaml com credenciais erradas
**Sintoma:** Spring Boot nao conectava ao PostgreSQL
**Causa:** Spring Initializr gera compose.yaml com POSTGRES_DB=mydatabase, USER=myuser, PASS=secret.
Os application.properties usavam postgres/postgres como padrao.
**Fix:** Atualizar compose.yaml para usar as mesmas credenciais do application.properties.
