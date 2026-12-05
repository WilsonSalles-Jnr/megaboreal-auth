# Padrões de Projeto

Este documento define as convenções obrigatórias para qualquer alteração neste repositório.
Todo agente deve segui-lo ao criar ou modificar código.

## Arquitetura: Hexagonal (Ports & Adapters)

O projeto segue arquitetura hexagonal. O domínio é o centro e **não pode depender de frameworks**.

```
com.megaboreal.authentication
├── domain/                        # NÚCLEO — Java puro, sem anotações de framework
│   ├── model/                     # Entidades de domínio (POJOs com Lombok): Company, User,
│   │                              #   Client, Product, Service, Principal, AuthSession
│   ├── exception/                 # Exceções de domínio: DomainException,
│   │                              #   InvalidCredentialsException, InvalidTokenException
│   └── port/
│       ├── in/                    # Casos de uso (interfaces que a app expõe)
│       └── out/                   # Portas de saída (o que o domínio precisa do mundo)
├── application/                   # Camada de aplicação
│   └── service/                   # Implementações dos casos de uso (port in)
└── infrastructure/
    └── adapter/
        ├── in/
        │   ├── web/               # Controllers REST e DTOs
        │   └── security/          # JwtAuthFilter, SecurityConfig
        └── out/
            ├── persistence/       # JPA entities, Spring Data repos, mappers, adapters
            ├── security/          # BCryptPasswordHasherAdapter, JwtTokenServiceAdapter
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
- **Exceções de domínio**: `DomainException` (400), `InvalidCredentialsException` (401) e
  `InvalidTokenException` (400) em `domain/exception`, traduzidas pelo `GlobalExceptionHandler`.
- **Mapeamento**: conversão domain ↔ entity é centralizada em `PersistenceMapper`
  (`infrastructure/adapter/out/persistence/mapper`). Nunca vazar `Entity` para fora do adapter.
- **Transações**: métodos de adapter que acessam associações lazy devem ser anotados com
  `@Transactional(readOnly = true)` (leitura) ou `@Transactional` (escrita).
- **Entidades JPA**: ficam em `infrastructure/adapter/out/persistence/entity`, sufixo `Entity`,
  nomes de tabela em plural snake_case.
- **Modelos de domínio**: POJOs em `domain/model`, sem anotações JPA. Enums de domínio em `domain/model`.
- **Validação de entrada**: Bean Validation (`jakarta.validation`) nos DTOs de entrada.
- **Erros**: respostas de erro padronizadas; exceções de domínio não devem vazar stack trace para o cliente.

## Persistência e migrations

- **Liquibase é a única fonte de verdade do schema.** `spring.jpa.hibernate.ddl-auto=validate`.
- Toda mudança de schema = novo changeset em `src/main/resources/db/changelog/changes/NNN-descricao.yaml`,
  incluído no `db.changelog-master.yaml`. Nunca editar changeset já aplicado.
- IDs: `bigint` auto-increment; timestamps `created_at`/`updated_at` (`timestamptz`) em toda tabela.
- Tabelas e colunas em **inglês**, plural snake_case (`companies`, `users`, `clients`, `products`, `services`).
- Soft delete via flag `active` (boolean) em vez de remoção física, quando aplicável.

## Segurança

- Autenticação **JWT stateless**; senha sempre com BCrypt, nunca persistir senha em claro.
- Dois públicos distintos: usuários internos (`users`) e clientes (`clients`) — tokens devem
  carregar o tipo de principal para autorização.
- Endpoints públicos: apenas os de autenticação; todo o resto exige token válido.
- Portas de saída de segurança já definidas: `PasswordHasher`, `TokenService`, `EmailSender`
  (domínio não conhece JWT, BCrypt nem SMTP).
- Exceções de negócio ficam em `domain/exception` (`DomainException`, `CredenciaisInvalidasException`,
  `TokenInvalidoException`) e são traduzidas para HTTP pelo `GlobalExceptionHandler`
  (`infrastructure/adapter/in/web`).
- O `Principal` autenticado é obtido via `SecurityContextHolder` → `authentication.getDetails()`
  nos controllers — nunca de dados do request.

## Como adicionar uma feature (checklist)

1. Modelos de domínio em `domain/model` (se novos).
2. Portas de saída em `domain/port/out` (se precisar persistir/consultar algo novo).
3. Caso de uso: interface em `domain/port/in` + implementação em `application/service`.
4. Adapter de entrada em `infrastructure/adapter/in/web` (controller + DTOs).
5. Adapter de saída em `infrastructure/adapter/out` (se aplicável).
6. Changeset Liquibase se houver mudança de schema.
7. Testes unitários do domínio/caso de uso; compilar com `./mvnw compile` (JDK 21).

## Build e execução

- JDK 21 obrigatório (`JAVA_HOME` deve apontar para JDK 21).
- `./mvnw.cmd compile` / `./mvnw.cmd test` / `./mvnw.cmd spring-boot:run`.
- Banco: PostgreSQL; configure via `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.
