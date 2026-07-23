# ??? TENANT SERVICE - PLANO DE IMPLEMENTAÇÃO MULTI-TENANCY
**Documento de Arquitetura e Roadmap | Personal4U - Microserviços**

---

## ?? STATUS ATUAL DO PROJETO

| Componente | Status | Progresso |
|-----------|--------|-----------|
| **auth-service** | ? Pronto | Possui `tenantId` em Credential |
| **user-service** | ?? 95% | Possui `tenantId` em User + **BUG ENCONTRADO** |
| **tenant-service** | ? Skeleton | 8 arquivos vazios (5% implementado) |
| **api-gateway** | ? Sem módulo | Precisa integração |
| **Docker Compose** | ? Faltando | Sem container tenant-service |
| **Database** | ?? Parcial | auth_db e user_db sem FK para tenant |

### ?? BUG CRÍTICO ENCONTRADO
```java
// ? ERRADO - user-service/User.java (linha 14)
private static UUID tenantId;  // Static compartilhado entre todos os usuários!

// ? CORRETO
private final UUID tenantId;   // Instância final por usuário
```
**Impacto**: Isolamento de dados de tenants quebrado. **CORRIGIR IMEDIATAMENTE**.

---

## ?? VISÃO ARQUITETURAL - MULTI-TENANCY

```mermaid
graph TB
    Client["Client (Frontend)"]
    Gateway["API Gateway<br/>(NestJS)"]
    
    Client -->|requests| Gateway
    
    Gateway -->|proxy| AuthSvc["Auth Service<br/>(Java 21)"]
    Gateway -->|proxy| UserSvc["User Service<br/>(Java 21)"]
    Gateway -->|proxy| TenantSvc["Tenant Service<br/>(Java 21)<br/>?? NOVO"]
    Gateway -->|proxy| OrderSvc["Order Service<br/>(Future)"]
    
    AuthSvc -->|consume| RabbitMQ["RabbitMQ<br/>(Events)"]
    UserSvc -->|consume| RabbitMQ
    TenantSvc -->|publish| RabbitMQ
    
    AuthSvc -->|HTTP| TenantSvc
    UserSvc -->|validate| TenantSvc
    
    AuthSvc --> AuthDB["PostgreSQL<br/>auth_db:5433"]
    UserSvc --> UserDB["PostgreSQL<br/>user_db:5434"]
    TenantSvc --> TenantDB["PostgreSQL<br/>tenant_db:5435<br/>?? NOVO"]
    
    style TenantSvc fill:#ff9999
    style TenantDB fill:#ff9999
```

---

## ??? ARQUITETURA HEXAGONAL - TENANT SERVICE

### Domain Layer ? (Pronto - ajustes menores)

```java
// ? Entidade de Domínio (pronta)
public class Tenant {
    private final UUID tenantId;
    private String logoImg;
    private String name;
    private String CNPJ;                    // Validação CNPJ necessária
    private String businessName;
    private String phone;
    private String stateRegistration;
    private String address;
    private String email;
    private String plan;                    // BASIC | PROFESSIONAL | ENTERPRISE
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean active;
    
    // Domain Logic:
    // - update() - domínio determina o que pode mudar
    // - isActive() - verificação de status
    // - canAddUser() - validar limite de usuários/plano
}

// ? Exceções de Domínio (prontas)
public class TenantNotFoundException extends RuntimeException {}
public class CnpjAlreadyExistsException extends RuntimeException {}
```

### Application Layer ?? (60% VAZIO - Necessário implementar)

**DTOs de Input/Output:**
```java
// Input
record CreateTenantRequest(
    String name,
    String cnpj,
    String businessName,
    String phone,
    String email,
    String plan
) {}

record UpdateTenantRequest(
    String name,
    String logoImg,
    String address,
    String phone,
    String email
) {}

// Output
record TenantResult(
    UUID id,
    String name,
    String cnpj,
    String businessName,
    String logoImg,
    String email,
    String plan,
    boolean active,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    static TenantResult from(Tenant tenant) { /* mapper */ }
}
```

**Use Cases (Input Ports):**
```java
// Interface - Application Service
public interface CreateTenantUseCase {
    TenantResult create(CreateTenantCommand cmd);
}

public interface GetTenantByIdUseCase {
    TenantResult getById(UUID tenantId);
}

public interface UpdateTenantUseCase {
    TenantResult update(UUID tenantId, UpdateTenantCommand cmd);
}

public interface ListAllTenantsUseCase {
    List<TenantResult> listAll(Pageable page);  // Apenas para ADMIN global
}

public interface DeactivateTenantUseCase {
    void deactivate(UUID tenantId);
}

// Implementação
@Service
@RequiredArgsConstructor
public class TenantApplicationService implements CreateTenantUseCase,
        GetTenantByIdUseCase, UpdateTenantUseCase {
    
    private final TenantRepository repository;
    private final TenantEventPublisher eventPublisher;
    
    @Transactional
    public TenantResult create(CreateTenantCommand cmd) {
        // 1. Validar CNPJ único
        // 2. Validar plan
        // 3. Criar entity
        // 4. Persistir
        // 5. Publicar evento TenantCreatedEvent
        // 6. Retornar DTO
    }
}
```

### Adapter Layer (In/Out) ?? (30% VAZIO)

**IN - Web Controller:**
```java
@RestController
@RequestMapping("/api/v1/tenants")
@RequiredArgsConstructor
public class TenantController {
    
    private final CreateTenantUseCase createTenantUseCase;
    private final GetTenantByIdUseCase getTenantByIdUseCase;
    private final UpdateTenantUseCase updateTenantUseCase;
    
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PublicEndpoint  // Admin creation: must verify in gateway
    public TenantResult create(@RequestBody @Valid CreateTenantRequest request) {
        return createTenantUseCase.create(
            new CreateTenantCommand(/* ... */)
        );
    }
    
    @GetMapping("/{tenantId}")
    public TenantResult getById(@PathVariable UUID tenantId) {
        // Verificação de tenant ownership feita em API Gateway
        return getTenantByIdUseCase.getById(tenantId);
    }
    
    @PutMapping("/{tenantId}")
    public TenantResult update(
        @PathVariable UUID tenantId,
        @RequestBody @Valid UpdateTenantRequest request
    ) {
        return updateTenantUseCase.update(
            tenantId,
            new UpdateTenantCommand(/* ... */)
        );
    }
}
```

**OUT - Persistence (JPA):**
```java
// Entity JPA
@Entity
@Table(name = "tenants", uniqueConstraints = @UniqueConstraint(columnNames = "cnpj"))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TenantJpaEntity {
    @Id
    private UUID id;
    
    @Column(nullable = false, length = 100)
    private String name;
    
    @Column(nullable = false, unique = true, length = 20)
    private String cnpj;
    
    @Column(nullable = false, length = 150)
    private String businessName;
    
    // ... outros campos
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    @Column(nullable = false)
    private boolean active = true;
}

// Repository
public interface TenantRepository extends JpaRepository<TenantJpaEntity, UUID> {
    Optional<TenantJpaEntity> findByCnpj(String cnpj);
    List<TenantJpaEntity> findAllByActive(boolean active, Pageable page);
}

// Adapter
@Component
public class TenantPersistenceAdapter {
    private final TenantRepository repository;
    private final TenantMapper mapper;
    
    public void save(Tenant tenant) {
        repository.save(mapper.toPersistence(tenant));
    }
    
    public Optional<Tenant> findById(UUID id) {
        return repository.findById(id)
            .map(mapper::toDomain);
    }
}
```

**OUT - Events (RabbitMQ):**
```java
// Event
public record TenantCreatedEvent(
    UUID eventId,
    UUID tenantId,
    String name,
    String cnpj,
    String email,
    LocalDateTime occurredAt
) {}

public record TenantUpdatedEvent(
    UUID eventId,
    UUID tenantId,
    String name,
    LocalDateTime occurredAt
) {}

// Publisher
@Component
@RequiredArgsConstructor
public class TenantEventPublisher {
    
    private final RabbitTemplate rabbitTemplate;
    
    public void publishTenantCreated(Tenant tenant) {
        TenantCreatedEvent event = new TenantCreatedEvent(
            UUID.randomUUID(),
            tenant.getTenantId(),
            tenant.getName(),
            tenant.getCNPJ(),
            tenant.getEmail(),
            LocalDateTime.now()
        );
        
        rabbitTemplate.convertAndSend(
            "personal4u.events",
            "tenant.created",
            event
        );
    }
}
```

---

## ?? INTEGRAÇÃO COM AUTH-SERVICE

### Fluxo de Registro com Tenant

```mermaid
sequenceDiagram
    Client->>Gateway: POST /api/auth/register
    Gateway->>AuthSvc: HTTP POST (tenantId no body)
    
    AuthSvc->>TenantSvc: HTTP GET /tenants/{tenantId}
    TenantSvc-->>AuthSvc: 200 OK { tenant data }
    
    AuthSvc->>AuthSvc: Create Credential(userId, tenantId)
    AuthSvc->>RabbitMQ: publish user.created { tenantId }
    
    RabbitMQ->>UserSvc: consume user.created
    UserSvc->>UserSvc: Create User(userId, tenantId)
    
    AuthSvc-->>Gateway: 201 { token, refreshToken }
    Gateway-->>Client: Set HttpOnly Cookie + response
```

### Mudanças em Auth-Service

```java
// ? Já existe em Credential (apenas validar FK)
public class Credential {
    private final UUID userId;
    private final UUID tenantId;  // ? Já existe
    // ...
}

// Flyway Migration - adicionar FK
ALTER TABLE credentials 
ADD CONSTRAINT fk_credentials_tenant_id 
FOREIGN KEY (tenant_id) REFERENCES tenants(id);

// Use Case - adicionar validação
@Transactional
public AuthResult register(RegisterCommand cmd) {
    // 1. Validar tenant exists (HTTP call to tenant-service)
    tenant = validateTenantExists(cmd.tenantId());
    
    // 2. Criar credential com tenantId
    credential = new Credential(
        userId, 
        cmd.tenantId(),  // ? Do request
        cmd.email(),
        hashPassword(cmd.password()),
        UserRole.RESTAURANT_OWNER
    );
    
    // 3. Persistir
    credentialRepository.save(credential);
    
    // 4. Publicar evento com tenantId ? (já implementado)
    eventPublisher.publishUserCreated(userId, cmd.tenantId());
}

// Erro se tenant não existe
public class TenantValidationException extends RuntimeException {
    public TenantValidationException(String tenantId) {
        super("Tenant not found: " + tenantId);
    }
}
```

### JWT Token - Adicionar tenant_id Claim

```java
// ? Atualizar JwtProviderAdapter
public String generateAccessToken(Credential credential) {
    return Jwts.builder()
        .subject(credential.getUserId().toString())
        .claim("tenant_id", credential.getTenantId().toString())  // ? NEW
        .claim("role", credential.getRole().name())
        .issuedAt(now)
        .expiration(expiresAt)
        .signWith(secretKey)
        .compact();
}
```

---

## ?? INTEGRAÇÃO COM USER-SERVICE

### ?? BUG FIX PRIORITÁRIO

```java
// ? ENCONTRADO - User.java (linha 14)
private static UUID tenantId;  // COMPARTILHADO ENTRE TODAS INSTÂNCIAS!

// ? CORRIGIR PARA
private final UUID tenantId;
```

### Ownership Checks nos Use Cases

```java
// GetUserByIdUseCase - validar mesmo tenant
public UserResult getUserById(UUID userId, UUID requestingTenantId) {
    User user = repository.findById(userId)
        .orElseThrow(() -> new UserNotFoundException(userId));
    
    // ? Ownership check
    if (!user.getTenantId().equals(requestingTenantId)) {
        throw new UnauthorizedException("User does not belong to this tenant");
    }
    
    return UserResult.from(user);
}

// UpdateUserUseCase - mesmo validation
public UserResult updateUser(UUID userId, UpdateUserCommand cmd, UUID requestingTenantId) {
    User user = repository.findById(userId)
        .orElseThrow(() -> new UserNotFoundException(userId));
    
    if (!user.getTenantId().equals(requestingTenantId)) {
        throw new UnauthorizedException("Cannot update user from another tenant");
    }
    
    user.updateProfile(cmd.name(), cmd.phone(), cmd.avatarUrl());
    repository.save(user);
    
    return UserResult.from(user);
}
```

### Database Migration

```sql
-- user-service migration: V3__add_tenant_fk.sql
ALTER TABLE users 
ADD CONSTRAINT fk_users_tenant_id 
FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE;

CREATE INDEX idx_users_tenant_id ON users(tenant_id);
```

---

## ?? INTEGRAÇÃO COM API-GATEWAY

### Novo Módulo Tenant

```
src/modules/tenant/
??? tenant.controller.ts
??? tenant.service.ts
??? tenant.module.ts
??? dto/
?   ??? create-tenant.request.ts
?   ??? update-tenant.request.ts
?   ??? tenant.response.ts
??? interceptors/
    ??? tenant-validation.interceptor.ts
```

### TenantModule

```typescript
// tenant.module.ts
@Module({
  imports: [HttpClientModule],
  controllers: [TenantController],
  providers: [TenantService],
  exports: [TenantService],  // Exportar para outros módulos
})
export class TenantModule {}

// tenant.service.ts
@Injectable()
export class TenantService {
  constructor(
    private readonly httpClient: HttpClient,
    private readonly config: ServicesConfigService,
    private readonly logger: Logger,
  ) {}
  
  createTenant(request: CreateTenantRequest, tenantId: string): Observable<TenantResponse> {
    return this.httpClient.post<TenantResponse>(
      `${this.config.tenantServiceUrl}/api/v1/tenants`,
      request,
      { headers: { 'X-Tenant-ID': tenantId } }
    ).pipe(
      timeout(this.config.httpClientTimeout),
      retry(3),
      catchError(this.handleError.bind(this))
    );
  }
  
  getTenantById(tenantId: string): Observable<TenantResponse> {
    return this.httpClient.get<TenantResponse>(
      `${this.config.tenantServiceUrl}/api/v1/tenants/${tenantId}`
    ).pipe(
      timeout(this.config.httpClientTimeout),
      catchError(this.handleError.bind(this))
    );
  }
  
  updateTenant(
    tenantId: string, 
    request: UpdateTenantRequest
  ): Observable<TenantResponse> {
    return this.httpClient.put<TenantResponse>(
      `${this.config.tenantServiceUrl}/api/v1/tenants/${tenantId}`,
      request,
      { headers: { 'X-Tenant-ID': tenantId } }
    ).pipe(
      timeout(this.config.httpClientTimeout),
      retry(2),
      catchError(this.handleError.bind(this))
    );
  }
  
  private handleError(error: HttpErrorResponse) {
    this.logger.error(`Tenant Service Error: ${error.message}`);
    return throwError(() => 
      new BadRequestException(`Tenant service error: ${error.statusText}`)
    );
  }
}
```

### TenantController (Proxy Pattern)

```typescript
// tenant.controller.ts
@Controller('api/tenants')
@UseGuards(JwtAuthGuard)
export class TenantController {
  constructor(private readonly tenantService: TenantService) {}
  
  @Post()
  @HttpCode(HttpStatus.CREATED)
  @Public()  // Endpoint público para criar tenant
  create(
    @Body() request: CreateTenantRequest,
  ): Observable<TenantResponse> {
    return this.tenantService.createTenant(request, request.tenantId);
  }
  
  @Get(':tenantId')
  @Roles('ADMIN', 'RESTAURANT_OWNER')
  getTenantById(
    @Param('tenantId') tenantId: string,
    @Request() req: any,
  ): Observable<TenantResponse> {
    // ? Validar que user pertence a este tenant
    if (req.user.tenant_id !== tenantId && req.user.role !== 'ADMIN') {
      throw new ForbiddenException('You cannot access this tenant');
    }
    
    return this.tenantService.getTenantById(tenantId);
  }
  
  @Put(':tenantId')
  @Roles('ADMIN', 'RESTAURANT_OWNER')
  updateTenant(
    @Param('tenantId') tenantId: string,
    @Body() request: UpdateTenantRequest,
    @Request() req: any,
  ): Observable<TenantResponse> {
    if (req.user.tenant_id !== tenantId && req.user.role !== 'ADMIN') {
      throw new ForbiddenException('You cannot update this tenant');
    }
    
    return this.tenantService.updateTenant(tenantId, request);
  }
}
```

### Tenant Validation Middleware

```typescript
// interceptors/tenant-validation.interceptor.ts
@Injectable()
export class TenantValidationInterceptor implements NestInterceptor {
  
  intercept(context: ExecutionContext, next: CallHandler): Observable<any> {
    const request = context.switchToHttp().getRequest();
    const tenantId = request.user?.tenant_id;
    const pathTenantId = request.params.tenantId;
    
    // Se há tenantId no path, validar isolamento
    if (pathTenantId && tenantId) {
      if (pathTenantId !== tenantId && request.user?.role !== 'ADMIN') {
        throw new ForbiddenException('Tenant isolation violation');
      }
    }
    
    // Adicionar tenantId ao request para próximos handlers
    request.tenantId = tenantId;
    
    return next.handle();
  }
}
```

### AppModule - Registrar TenantModule

```typescript
@Module({
  imports: [
    ApplicationConfigModule,
    LoggerModule.forRootAsync({ /* ... */ }),
    ThrottlerModule.forRootAsync({ /* ... */ }),
    HttpClientModule,
    AuthModule,
    UserModule,
    TenantModule,  // ? NEW
    PassportModule,
    JwtModule.registerAsync({ /* ... */ }),
  ],
  controllers: [AppController],
  providers: [AppService, { provide: APP_GUARD, useClass: ThrottlerGuard }],
})
export class AppModule {}
```

### Config Updates

```typescript
// config/services/services-config.service.ts
@Injectable()
export class ServicesConfigService {
  readonly authServiceUrl = this.config.get('AUTH_SERVICE_URL');
  readonly userServiceUrl = this.config.get('USER_SERVICE_URL');
  readonly tenantServiceUrl = this.config.get('TENANT_SERVICE_URL');  // ? NEW
  readonly orderServiceUrl = this.config.get('ORDER_SERVICE_URL');
  
  // ...
}
```

---

## ?? DOCKER COMPOSE - Configuração

### Novo Container - PostgreSQL Tenant

```yaml
# postgres-tenant - Banco do Tenant Service
postgres-tenant:
  image: postgres:17
  container_name: personal4u-postgres-tenant
  environment:
    POSTGRES_DB: tenant_db
    POSTGRES_USER: postgres
    POSTGRES_PASSWORD: postgres
  ports:
    - "5435:5432"
  volumes:
    - postgres-tenant-data:/var/lib/postgresql/data
  healthcheck:
    test: ["CMD-SHELL", "pg_isready -U postgres -d tenant_db"]
    interval: 5s
    timeout: 5s
    retries: 10
```

### Novo Container - Tenant Service

```yaml
# tenant-service
tenant-service:
  build:
    context: ./tenant-service
    dockerfile: Dockerfile
  container_name: personal4u-tenant-service
  ports:
    - "8082:8080"
  environment:
    SPRING_DATASOURCE_URL: jdbc:postgresql://postgres-tenant:5432/tenant_db
    SPRING_DATASOURCE_USERNAME: postgres
    SPRING_DATASOURCE_PASSWORD: postgres
    SPRING_DOCKER_COMPOSE_ENABLED: "false"
    SPRING_RABBITMQ_HOST: rabbitmq
    SPRING_RABBITMQ_USERNAME: admin
    SPRING_RABBITMQ_PASSWORD: admin
    JWT_SECRET: dev-secret-change-in-production-min-32-chars!!
  depends_on:
    postgres-tenant:
      condition: service_healthy
    rabbitmq:
      condition: service_healthy
  networks:
    - personal4u-network
```

### Atualizar API Gateway Container

```yaml
api-gateway:
  # ... (existing config)
  environment:
    # ... (existing)
    TENANT_SERVICE_URL: http://tenant-service:8082  # ? NEW
  depends_on:
    # ... (existing)
    - tenant-service  # ? NEW
```

### Networks (se usar)

```yaml
networks:
  personal4u-network:
    driver: bridge

volumes:
  postgres-tenant-data:
  # ... (existing)
```

---

## ?? ROADMAP DETALHADO (18 Tasks)

### **PHASE 1: Tenant-Service Core** ?? ~8h (BLOCKER)

#### Task 1.1: Fix Bug em User.java ?? CRITICAL
- [ ] Arquivo: `user-service/src/main/java/.../domain/model/User.java`
- [ ] Mudar: `private static UUID tenantId` ? `private final UUID tenantId`
- [ ] Validar: Construtor recebe `tenantId` como parâmetro
- [ ] Teste: Garantir que cada User tem seu próprio tenantId
- **Risco**: Isolamento de dados completamente quebrado se não fazer

#### Task 1.2: Criar Flyway Migration
- [ ] Arquivo: `tenant-service/src/main/resources/db/migration/V1__create_tenants_table.sql`
- [ ] Schema:
  ```sql
  CREATE TABLE tenants (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(100) NOT NULL,
    cnpj VARCHAR(20) UNIQUE NOT NULL,
    business_name VARCHAR(150) NOT NULL,
    logo_img VARCHAR(500),
    email VARCHAR(120) NOT NULL,
    phone VARCHAR(20),
    state_registration VARCHAR(50),
    address TEXT,
    plan VARCHAR(50) NOT NULL,
    active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
  );
  ```

#### Task 1.3: Criar TenantJpaEntity + TenantRepository
- [ ] `tenant-service/src/main/.../adapter/out/persistence/TenantJpaEntity.java`
- [ ] `tenant-service/src/main/.../adapter/out/persistence/TenantRepository.java`
- [ ] Incluir queries: findByCnpj(), findByActive()
- [ ] Usar Lombok (@Entity, @Data, @NoArgsConstructor, @AllArgsConstructor)

#### Task 1.4: Implementar TenantApplicationService
- [ ] Arquivo: `tenant-service/src/main/.../application/service/TenantApplicationService.java`
- [ ] Implementar:
  - `create(CreateTenantCommand)` ? TenantResult
  - `getById(UUID)` ? TenantResult
  - `update(UUID, UpdateTenantCommand)` ? TenantResult
  - `listAll(Pageable)` ? List<TenantResult>
  - `deactivate(UUID)`
- [ ] Usar @Transactional
- [ ] Publicar eventos via RabbitMQ

#### Task 1.5: Implementar TenantController
- [ ] Arquivo: `tenant-service/src/main/.../adapter/in/web/controller/TenantController.java`
- [ ] Endpoints:
  - `POST   /api/v1/tenants` - @Public
  - `GET    /api/v1/tenants/{tenantId}`
  - `PUT    /api/v1/tenants/{tenantId}`
  - `GET    /api/v1/tenants?page=0&size=20` - @Admin
- [ ] Validações com @Valid e @Validated

#### Task 1.6: Implementar TenantEventPublisher
- [ ] Arquivo: `tenant-service/src/main/.../adapter/out/messaging/TenantEventPublisher.java`
- [ ] Métodos:
  - `publishTenantCreated(Tenant)`
  - `publishTenantUpdated(Tenant)`
- [ ] Usar RabbitTemplate
- [ ] Publicar em exchange: `personal4u.events`

---

### **PHASE 2: Tenant-Service Events** ?? ~2h

#### Task 2.1: Criar DTOs de Evento
- [ ] Arquivo: `tenant-service/src/main/.../application/event/TenantCreatedEvent.java`
- [ ] Arquivo: `tenant-service/src/main/.../application/event/TenantUpdatedEvent.java`
- [ ] Records com fields: eventId, tenantId, name, cnpj, email, occurredAt

#### Task 2.2: Configurar RabbitMQ
- [ ] Arquivo: `tenant-service/src/main/.../config/RabbitMqConfig.java` (completar)
- [ ] Criar bindings para:
  - `tenant.created` ? personal4u.events
  - `tenant.updated` ? personal4u.events
- [ ] Usar @Configuration com @Bean para criar exchanges e queues

---

### **PHASE 3: Integração Auth-Service** ?? ~6h

#### Task 3.1: Adicionar HTTP Client em Auth-Service
- [ ] Criar: `auth-service/src/main/.../adapter/out/external/TenantServiceClient.java`
- [ ] Método: `validateTenantExists(UUID tenantId)` ? throws TenantValidationException
- [ ] Usar RestTemplate ou WebClient com timeout de 5s
- [ ] Implementar retry logic (3 tentativas)

#### Task 3.2: Adicionar Validação em CreateCredentialUseCase
- [ ] Arquivo: `auth-service/src/main/.../application/port/in/RegisterUseCase.java`
- [ ] Antes de criar credential:
  ```java
  tenant = tenantServiceClient.validateTenantExists(cmd.tenantId());
  if (!tenant.isActive()) {
      throw new TenantInactiveException();
  }
  ```

#### Task 3.3: Atualizar Error Handling
- [ ] Adicionar exceção: `TenantValidationException extends RuntimeException`
- [ ] GlobalExceptionHandler para mapear a 400 Bad Request
- [ ] Mensagem: "Invalid tenant: tenant does not exist or is inactive"

#### Task 3.4: Atualizar JwtProviderAdapter
- [ ] Adicionar claim: `tenant_id` ao JWT token
- [ ] Campo no token:
  ```json
  {
    "sub": "user-id-uuid",
    "tenant_id": "tenant-id-uuid",
    "role": "RESTAURANT_OWNER",
    "iat": 1234567890,
    "exp": 1234568890
  }
  ```

#### Task 3.5: Migração Flyway Auth-DB
- [ ] Arquivo: `auth-service/src/main/resources/db/migration/V3__add_tenant_fk.sql`
- [ ] Adicionar:
  ```sql
  ALTER TABLE credentials 
  ADD CONSTRAINT fk_credentials_tenant_id 
  FOREIGN KEY (tenant_id) REFERENCES tenants(id);
  ```
- [ ] **Problema**: auth-service não tem tabela tenants! 
  - Solução 1: auth-service faz query remote em tenant-service (via HTTP)
  - Solução 2: Replicar tenant_id em credentials (sem FK)
  - **Recomendação**: Solução 1 (HTTP validation durante registro)

---

### **PHASE 4: Integração User-Service** ?? ~4h

#### Task 4.1: Fix tenantId em User.java (FEITO em Task 1.1)
- [ ] Confirmar mudança foi aplicada

#### Task 4.2: Adicionar Ownership Check em GetUserByIdUseCase
- [ ] Arquivo: `user-service/src/main/.../application/service/GetUserByIdUseCase.java`
- [ ] Código:
  ```java
  if (!user.getTenantId().equals(requestingTenantId)) {
      throw new ForbiddenException("User does not belong to this tenant");
  }
  ```

#### Task 4.3: Adicionar Ownership Check em UpdateUserUseCase
- [ ] Similar ao anterior para PUT /users/:id

#### Task 4.4: Migração Flyway User-DB
- [ ] Arquivo: `user-service/src/main/resources/db/migration/V3__add_tenant_fk.sql`
- [ ] Adicionar FK e índice (mesmo padrão que auth)

---

### **PHASE 5: Integração API-Gateway** ?? ~5h (HIGH-RISK)

#### Task 5.1: Criar TenantModule
- [ ] Pasta: `api-gateway/src/modules/tenant/`
- [ ] Arquivos:
  - `tenant.module.ts` - @Module com imports/exports
  - `tenant.service.ts` - HttpClient proxy
  - `tenant.controller.ts` - @RestController

#### Task 5.2: Implementar TenantService
- [ ] Métodos:
  - `createTenant(request, tenantId)` ? POST
  - `getTenantById(tenantId)` ? GET
  - `updateTenant(tenantId, request)` ? PUT
- [ ] Includes: timeout, retry, error handling

#### Task 5.3: Implementar TenantController
- [ ] Endpoints:
  - `POST /api/tenants` - public
  - `GET /api/tenants/:tenantId` - authenticated + ownership check
  - `PUT /api/tenants/:tenantId` - authenticated + ownership check
- [ ] Usar guards @UseGuards(JwtAuthGuard)
- [ ] Usar decorator @Roles('RESTAURANT_OWNER', 'ADMIN')

#### Task 5.4: Implementar TenantValidationInterceptor
- [ ] Validar isolamento de tenant em cada request
- [ ] Lançar ForbiddenException se tenant_id do path ? tenant_id do JWT

#### Task 5.5: Atualizar AppModule + Config
- [ ] Importar TenantModule em AppModule
- [ ] Adicionar TENANT_SERVICE_URL em ServicesConfigService
- [ ] Adicionar em app.config.ts (development/production)

---

### **PHASE 6: Docker + Testing** ?? ~3h

#### Task 6.1: Atualizar docker-compose.yml
- [ ] Adicionar postgres-tenant container (porta 5435)
- [ ] Adicionar tenant-service container (porta 8082)
- [ ] Atualizar api-gateway com TENANT_SERVICE_URL

#### Task 6.2: E2E Test - Full Tenant Registration Flow
- [ ] Teste: Register ? Create Tenant ? Login ? Get Tenant
- [ ] Validar: tenant_id está no JWT
- [ ] Validar: User está isolado por tenant

---

## ?? SECURITY CHECKLIST

### Data Isolation
- [ ] ? Todas queries adicionam `WHERE tenant_id = :tenantId`
- [ ] ? JWT contém `tenant_id` claim
- [ ] ? Endpoints validam ownership antes de operação
- [ ] ? Deleted records mantêm tenant isolado (soft delete com tenant_id)

### Authentication & Authorization
- [ ] ? Tenant owner (RESTAURANT_OWNER) gerencia seu tenant
- [ ] ? ADMIN global pode ver todos tenants (view-only)
- [ ] ? User não pode fazer cross-tenant queries
- [ ] ? RefreshToken vinculado a tenant

### Network Security
- [ ] ? RabbitMQ validates tenantId in messages
- [ ] ? Internal HTTP calls (auth?tenant) autenticadas com JWT
- [ ] ? CORS_CREDENTIALS: true (validação strict)
- [ ] ? CORS_ORIGINS: apenas domínios conhecidos

### Compliance
- [ ] ? CNPJ é PII - redact em logs (já configurado em Pino)
- [ ] ? Emails são PII - usar pseudonimização em analytics
- [ ] ? Backups isolados por tenant (future)

---

## ?? ESTIMATED EFFORT

| Phase | Tasks | Complexity | Hours | Owner |
|-------|-------|-----------|-------|-------|
| 1 | 6 | High | 8h | Backend Lead |
| 2 | 2 | Low | 2h | Backend |
| 3 | 5 | High | 6h | Backend (Auth) |
| 4 | 4 | Medium | 4h | Backend (User) |
| 5 | 5 | Very High | 5h | Backend + Gateway |
| 6 | 2 | Medium | 3h | QA + DevOps |
| **TOTAL** | **24** | | **28h** | |

**Timeline**: 3-4 days (8h/day) com equipe de 2 pessoas

---

## ?? RISK MITIGATION

| Risk | Probability | Impact | Mitigation |
|------|------------|--------|-----------|
| Isolamento de dados quebrado | High | Critical | Unit tests com assertions de tenantId |
| JWT token sem tenant_id | Medium | High | Code review antes de merge |
| Cross-tenant data access | Medium | Critical | Integration tests com 2+ tenants |
| Gateway routing incorreto | Low | Medium | E2E tests em docker-compose |
| Performance queries | Low | Medium | Índices em tenant_id (DB) |

---

## ??? DATABASE SCHEMA

### tenant-service/V1__create_tenants_table.sql

```sql
CREATE TABLE tenants (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  name VARCHAR(100) NOT NULL,
  cnpj VARCHAR(20) UNIQUE NOT NULL,
  business_name VARCHAR(150) NOT NULL,
  logo_img VARCHAR(500),
  email VARCHAR(120) NOT NULL,
  phone VARCHAR(20),
  state_registration VARCHAR(50),
  address TEXT,
  plan VARCHAR(50) NOT NULL CHECK (plan IN ('BASIC', 'PROFESSIONAL', 'ENTERPRISE')),
  active BOOLEAN DEFAULT true,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP,
  
  CONSTRAINT cnpj_format CHECK (cnpj ~ '^\d{2}\.\d{3}\.\d{3}/\d{4}-\d{2}$')
);

CREATE INDEX idx_tenants_cnpj ON tenants(cnpj);
CREATE INDEX idx_tenants_active ON tenants(active);
```

### tenant-service/V2__create_tenant_members_table.sql (Future)

```sql
CREATE TABLE tenant_members (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
  user_id UUID NOT NULL,
  role VARCHAR(50) NOT NULL CHECK (role IN ('OWNER', 'MANAGER', 'EMPLOYEE')),
  joined_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  
  UNIQUE(tenant_id, user_id)
);

CREATE INDEX idx_tenant_members_tenant ON tenant_members(tenant_id);
CREATE INDEX idx_tenant_members_user ON tenant_members(user_id);
```

---

## ? VALIDATION RULES

```java
// CNPJ: XX.XXX.XXX/XXXX-XX
@Pattern(regexp = "^\\d{2}\\.\\d{3}\\.\\d{3}/\\d{4}-\\d{2}$", 
         message = "CNPJ format invalid")
private String cnpj;

// Plan: enum
@NotNull
@Enumerated(EnumType.STRING)
private Plan plan;  // BASIC | PROFESSIONAL | ENTERPRISE

// Email
@Email
private String email;

// Phone: internacional +55 11 99999-9999
@Pattern(regexp = "^\\+?\\d{1,3}\\s?\\d{1,14}$")
private String phone;

// Name
@NotBlank
@Size(min = 3, max = 100)
private String name;
```

---

## ?? LESSONS LEARNED

1. **Static fields in entity classes** = disaster (bug encontrado)
2. **Multi-tenancy desde início** = menos refactoring depois
3. **Isolamento em DB level** = 3 camadas proteção (FK + validation + JWT)
4. **Events para comunicação inter-tenant** = decoupling
5. **CNPJ é PII** = redact em logs + backups

---

## ?? PRÓXIMOS PASSOS

**ANTES de começar implementação:**

1. ? Revisar este documento com Time
2. ? Confirmar prioridades (Phase 1 é blocker)
3. ? Fix bug em User.java (Task 1.1)
4. ? Alocar recursos (28h estimado)
5. ? Criar PR com este doc

**Iniciar Phase 1 assim que aprovado.**

---

**Versão**: 1.0  
**Data**: 2026-07-23  
**Status**: ? Pronto para implementação  
**Aprovação**: Pendente
