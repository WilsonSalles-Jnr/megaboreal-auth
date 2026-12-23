# Padrões de Projeto

Este documento define as convenções obrigatórias para qualquer alteração neste repositório.
Todo agente deve segui-lo ao criar ou modificar código.

## Arquitetura: Hexagonal (Ports & Adapters)

O projeto segue arquitetura hexagonal. O domínio é o centro e **não pode depender de frameworks**.

```
com.megaboreal.authentication
├── domain/                        # NÚCLEO — Java puro, sem anotações de framework
│   ├── model/                     # Modelos de domínio (POJOs com Lombok): User, IdentityLink,
│   │                              #   Matriz, Organization, Branch, Membership, Role, Plan, PlanVersion,
│   │                              #   Subscription, Invitation, AuditEvent, IdentityProfile...
│   ├── exception/                 # Exceções de domínio: DomainException, ForbiddenException
│   └── port/
│       ├── in/                    # Casos de uso (interfaces que a app expõe)
│       └── out/                   # Portas de saída (o que o domínio precisa do mundo)
├── application/                   # Camada de aplicação
│   └── service/                   # Implementações dos casos de uso (port in)
└── infrastructure/
    └── adapter/
        ├── in/
        │   ├── web/               # Controllers REST e DTOs (records)
        │   └── security/          # SecurityConfig, JwtDecoderConfig, AudienceValidator,
        │                          #   AppSecurityProperties
        └── out/
            ├── persistence/       # JPA entities, Spring Data repos, mappers, adapters
            ├── notification/      # EmailSender adapters
            └── i18n/              # SpringMessagesAdapter
```

### Regras por camada

| Camada | Pode depender de | Não pode depender de |
|---|---|---|
| `domain` | Java puro, Lombok | Spring, JPA, Jackson |
| `application` | `domain` | `infrastructure` (exceto via portas) |
| `infrastructure/adapter/in` | `domain`, `application` | — |
| `infrastructure/adapter/out` | `domain` (implementa portas) | `application` |

## Convenções de código

- **Nomenclatura**: URLs, atributos JSON, parâmetros, variáveis, classes, métodos, campos,
  tabelas, colunas e chaves i18n em **inglês**. Única exceção conceitual: `cpf` e `cnpj`
  (identificadores fiscais brasileiros, mantidos por serem siglas do domínio).
- **i18n**: mensagens voltadas ao usuário nunca são hardcoded — usar a porta `Messages`
  (`domain/port/out`). Arquivos em `src/main/resources/i18n/messages*.properties`, UTF-8,
  com `messages.properties` em inglês (default), `messages_pt_BR.properties` e
  `messages_es.properties`. Novas chaves devem ser adicionadas nos três arquivos.
- **Lombok**: `@Getter @Setter` em models e entities; injeção por construtor (sem `@Autowired` em campo).
- **Nomenclatura de portas**: interfaces em `domain/port/out` terminam em `Repository` (ex.: `UserRepository`).
  Implementações JPA em `infrastructure/adapter/out/persistence/repository` terminam em `JpaRepository`
  (ex.: `UserJpaRepository`), e os adapters que implementam as portas terminam em `Adapter`.
- **Exceções de domínio**: `DomainException` (400) e `ForbiddenException` (403) em
  `domain/exception`, traduzidas pelo `GlobalExceptionHandler`.
- **Mapeamento**: conversão domain ↔ entity é centralizada em `PersistenceMapper`
  (`infrastructure/adapter/out/persistence/mapper`). Nunca vazar `Entity` para fora do adapter.
- **Transações**: métodos de adapter que acessam associações lazy devem ser anotados com
  `@Transactional(readOnly = true)` (leitura) ou `@Transactional` (escrita).
- **Entidades JPA**: ficam em `infrastructure/adapter/out/persistence/entity`, sufixo `Entity`,
  `@Table(schema = "authentication")`, nomes de tabela em plural snake_case.
- **Modelos de domínio**: POJOs em `domain/model`, sem anotações JPA. Enums de domínio em `domain/model`.
- **Validação de entrada**: Bean Validation (`jakarta.validation`) nos DTOs de entrada (records).
- **Erros**: respostas de erro padronizadas; exceções de domínio não devem vazar stack trace para o cliente.

## Persistência e migrations

- **Liquibase é a única fonte de verdade do schema.** `spring.jpa.hibernate.ddl-auto=validate`.
- Todas as tabelas ficam no schema PostgreSQL **`authentication`** (não `public`), via
  `spring.jpa.properties.hibernate.default_schema=authentication` e `referencedTableSchemaName`
  nas FKs dos changesets.
- Toda mudança de schema = novo changeset em `src/main/resources/db/changelog/changes/NNN-descricao.yaml`,
  incluído no `db.changelog-master.yaml`. Nunca editar changeset já aplicado.
- IDs: `UUID` (identidade) ou `bigint` auto-increment; timestamps `created_at`/`updated_at` (`timestamptz`).
- Tabelas e colunas em **inglês**, plural snake_case (`users`, `organizations`, `memberships`...).
- Soft delete via flag de status (`active`/`status`) em vez de remoção física, quando aplicável.
- Tabelas de junção `@ManyToMany` (`membership_roles`, `role_permissions`) têm `created_at`
  com `DEFAULT now()` — o Hibernate só insere as colunas de junção nesses inserts.

## Segurança

- **Esta API é um OAuth2 Resource Server — não emite tokens nem autentica senhas.**
  O IdP é o **Keycloak** (ver `docs/segurança/guia-seguranca-identity-platform-saas.md`).
  Não adicionar emissão de JWT, login por senha ou JWKS próprio.
- JWKS configurado via `app.security.oidc` (`OIDC_ISSUER_URI` / `OIDC_JWK_SET_URI`);
  audience opcional via `JWT_AUDIENCE`. Validação de `iss` sempre; `aud` quando configurada.
- A identidade local é resolvida por `(iss, sub)` do JWT via `identity_links`
  (`IdentityContextService`) — usuários desconhecidos são provisionados automaticamente.
  **Todo caso de uso que chama `currentUser()` não pode ser `@Transactional(readOnly = true)`**:
  em transação read-only o Hibernate não faz flush, e o provisionamento do primeiro login
  seria silenciosamente descartado (o usuário "novo" teria id diferente a cada chamada).
  Atenção: no Spring Security 7 o principal da autenticação Bearer é
  `OAuth2AuthenticatedPrincipal` (não `Jwt`) — ler claims via `getAttributes()`
  ou tratar os dois formatos (ver `IdentityContextService.claims()`).
- Autorização **não** vem do token: é por membership (user↔matriz) → role → permission,
  avaliada no backend por `AuthorizationService.hasPermission(authentication, permission, matrizId)`
  (escopo de matriz) ou `hasPermissionForOrganization(..., organizationId)` (escopo de empresa,
  resolve organization→matriz e aplica `membership_organization_scopes`) em `@PreAuthorize`.
  O JWT só prova identidade.
- **Plano ≠ role**: limites de uso são *entitlements* da subscription (`plan_entitlements`),
  nunca permissões de role.
- Exceções de negócio ficam em `domain/exception` (`DomainException`, `ForbiddenException`)
  e são traduzidas para HTTP pelo `GlobalExceptionHandler`
  (`infrastructure/adapter/in/web`).
- Portas de saída de integração: `EmailSender`, `Messages`.
  `SecureTokenService` (`application/service`) gera tokens opacos para convites —
  SHA-256 hash em repouso, nunca JWT.
- Endpoints são **deny-by-default**: `anyRequest().authenticated()` no `SecurityConfig`.
  Não criar rotas públicas sem justificativa explícita.

## Como adicionar uma feature (checklist)

1. Modelos de domínio em `domain/model` (se novos).
2. Portas de saída em `domain/port/out` (se precisar persistir/consultar algo novo).
3. Caso de uso: interface em `domain/port/in` + implementação em `application/service`.
4. Adapter de entrada em `infrastructure/adapter/in/web` (controller + DTOs).
5. Adapter de saída em `infrastructure/adapter/out` (se aplicável).
6. Se o endpoint exigir permissão nova: changeset Liquibase adicionando a permissão em
   `permissions` e os vínculos em `role_permissions`, e `@PreAuthorize` no controller.
7. Changeset Liquibase se houver mudança de schema.
8. Testes unitários do domínio/caso de uso; compilar com `./mvnw compile` (JDK 21).

## Build e execução

- JDK 21 obrigatório (`JAVA_HOME` deve apontar para JDK 21).
- `./mvnw.cmd compile` / `./mvnw.cmd test` / `./mvnw.cmd spring-boot:run`.
- Banco: PostgreSQL; configure via `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.
- IdP: configure `OIDC_ISSUER_URI` (ou `OIDC_JWK_SET_URI`) — sem isso a aplicação não sobe.
- Dev local: `docker compose up -d keycloak` sobe um Keycloak (`:8180`) com o realm
  `megaboreal` importado de `docker/keycloak/megaboreal-realm.json` (usuário de teste
  `smoke`/`smoke123`, client público `megaboreal-app`). Depois rode a app com
  `OIDC_ISSUER_URI=http://localhost:8180/realms/megaboreal`.
- E-mail: `app.mail.provider` (`MAIL_PROVIDER`) define o envio — `log` (default, só loga)
  ou `smtp`. Para testes locais/homologação, `docker compose up -d mailpit` sobe um
  Mailpit (SMTP em `:1025`, UI em `http://localhost:8025`) e a app deve rodar com
  `MAIL_PROVIDER=smtp` (opcional: `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`,
  `MAIL_PASSWORD`, `MAIL_SMTP_AUTH`, `MAIL_SMTP_STARTTLS`, `MAIL_FROM`).
