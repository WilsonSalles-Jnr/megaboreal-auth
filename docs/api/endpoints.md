# Especificação de Endpoints

Documento orientador da API REST. Define convenções e o catálogo de endpoints.
**Status: clientes (B2C) e autenticação/gestão de usuários B2B implementados; catálogo e autoatendimento pendentes.**

## Convenções gerais

- Base path: `/api` — todos os paths, atributos JSON, parâmetros e variáveis em **inglês**
- Formato: JSON (`application/json`), UTF-8
- Autenticação: `Authorization: Bearer <jwt>` (JWT emitido no login, expiração configurável via `JWT_EXPIRATION_MS`)
- Assinatura JWT: **RS256** com `kid` no header e claim `iss=megaboreal-auth`. Tokens **HS256 legados**
  (emitidos antes da migração) ainda são aceitos na validação enquanto `JWT_SECRET` estiver configurado.
  Chaves via `JWT_PRIVATE_KEY`/`JWT_PUBLIC_KEY` (PEM PKCS8/X509 ou base64); sem elas, o app gera um par
  RSA efêmero (apenas dev — tokens invalidam no restart). Chaves públicas antigas para rotação:
  `JWT_EXTRA_PUBLIC_KEYS` no formato `kid=base64ouPem;kid2=...`.
- Internacionalização: header `Accept-Language` (`en` default, `pt-BR`, `es`); mensagens de erro/sucesso
  são localizadas via `i18n/messages*.properties`
- Erros: corpo JSON `{ "status": <http>, "message": "...", "timestamp": "..." }`;
  erros de validação incluem `fields` com detalhes por campo
- IDs: `Long` sequenciais expostos como número
- Listagens: retornar apenas registros `active = true`, salvo indicação contrária
- Rate limiting: não implementado (pendente)

## JWKS — chaves públicas JWT ✅ implementado

Endpoint **público, fora do base path `/api`**: `GET /.well-known/jwks.json`.

Retorna o JWKS (JSON Web Key Set) com as chaves públicas usadas para validar os JWTs
emitidos por esta API — permite que as demais APIs da plataforma validem tokens
localmente (assinatura + expiração) sem chamar este serviço.

```json
{ "keys": [ { "kty": "RSA", "kid": "megaboreal-key-1", "use": "sig", "alg": "RS256", "n": "...", "e": "..." } ] }
```

- Somente chaves públicas são expostas — nunca material privado.
- Headers: `Cache-Control: public, max-age=300` + `ETag` (suporta `If-None-Match` → 304).
- **Convenção para consumidores**: fixar `alg=RS256` (rejeitar `alg=none` e HS256 — *algorithm
  confusion*), cachear o JWKS por `kid` e refazer o fetch apenas quando chegar token com `kid`
  desconhecido.
- Claims do token permanecem: `sub` (email), `type`, `id`, `name`, `companyId`, `headquartersId`,
  `profile`, `iss=megaboreal-auth`, `iat`, `exp`.

## Autenticação — clients (pública) ✅ implementado

Controller: `ClientAuthController` (`/api/clients`). Todos os endpoints abaixo são públicos.

| Método | Endpoint | Body | Resposta | Descrição |
|---|---|---|---|---|
| POST | `/api/clients/signup` | `ClientRegistrationRequest` | `201 ClientResponse` | B2C sign-up. Generates a verification token (24h) sent by email. Duplicate email/CPF → 400. |
| POST | `/api/clients/login` | `LoginRequest` | `200 AuthResponse` | Returns JWT (`type=CLIENT`). Invalid credentials → 401; unverified email → 400. |
| POST | `/api/clients/verify` | `TokenRequest` | `200 MessageResponse` | Confirms email with the received token. Invalid/expired token → 400. |
| POST | `/api/clients/recover-password` | `LoginRequest` (uses `email`) | `200 MessageResponse` | Generates a recovery token (60min) sent by email. Always 200, even if email doesn't exist (anti-enumeration). |
| POST | `/api/clients/reset-password` | `ResetPasswordRequest` | `200 MessageResponse` | Resets password with a valid token. Invalid/expired token → 400; password < 8 chars → 400. |

**Nota:** o envio de e-mail é um stub (`LoggingEmailSenderAdapter`) que registra o corpo no log —
o token aparece no log da aplicação em ambiente de desenvolvimento.

### Implemented DTOs (all field names in English)

- `ClientRegistrationRequest { name*, email*, cpf* (11-14), password* (8-72), phone? }`
- `LoginRequest { email*, password* }`
- `TokenRequest { token* }`
- `ResetPasswordRequest { token*, newPassword* (8-72) }`
- `AuthResponse { token, type, name, email, companyId, headquartersId }` — `type` is `CLIENT` or `USER`
- `ClientResponse { id, name, email, cpf, phone, emailVerified }` — never exposes `passwordHash` or tokens
- `MessageResponse { message }` — `message` is localized via `Accept-Language`

## Autenticação — company (pública) ✅ implementado

Controller: `CompanyAuthController` (`/api/auth`). Ambos os endpoints são públicos.

| Método | Endpoint | Body | Resposta | Descrição |
|---|---|---|---|---|
| POST | `/api/auth/signup` | `CompanySignupRequest` | `201 Company` | B2B sign-up: creates the `headquarters` (with the chosen plan), the first `company` and the `ADMIN` user in a single transaction. `planCode` must be `BASIC`, `MEDIUM` or `MAX`. Duplicate CNPJ (headquarters or company) or admin email → 400. |
| POST | `/api/auth/login` | `LoginRequest` | `200 AuthResponse` | Internal user login. Returns JWT (`type=USER`) with `companyId`, `headquartersId` and profile. Invalid credentials or inactive user → 401. |

### Implemented DTOs (company auth)

- `CompanySignupRequest { headquartersName*, headquartersCnpj* (11-14), planCode*, companyName*, companyCnpj* (11-14), adminName*, adminEmail*, adminPassword* (8-72) }`
- `Company` (domain response) — includes nested `headquarters` and `plan`; never exposes `passwordHash`

### Plans (B2B)

Seeded by Liquibase (changeset `006-seed-plans`), `code` is the stable identifier:

| code | max users per headquarters | monthly price |
|---|---|---|
| `BASIC` | 1 (admin only) | 49.90 |
| `MEDIUM` | 3 | 99.90 |
| `MAX` | 5 | 199.90 |

The user limit is enforced by `CompanyUserService` against `plan.maxUsers` (count of all users in the
headquarters, including the admin). Reaching the limit → 400 `error.plan.user.limit`.

## Internal users — company management ✅ implementado

Controller: `UsersController` (`/api/users`). Requires internal user JWT (`type=USER`); reads
`Principal` from `SecurityContext` — `headquartersId` always comes from the token, never from the request.

| Método | Endpoint | Descrição | Status |
|---|---|---|---|
| GET | `/api/users` | Lists users of the caller's headquarters (`profile`, `active`). Any internal user. | ✅ |
| POST | `/api/users` | Registers a `USER` in the caller's headquarters. **ADMIN only** → 403 otherwise. Enforces the plan user limit → 400. Duplicate email → 400. | ✅ |
| PUT | `/api/users/{id}` | Update user | ⏳ pendente |
| DELETE | `/api/users/{id}` | Deactivate user (soft delete) | ⏳ pendente |
| GET | `/api/companies/me` | Authenticated user's company data | ⏳ pendente |

## Catalog — products and services

Requires internal user JWT for writes; authenticated clients can read.

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/api/products` | List active company products |
| POST | `/api/products` | Register product (internal) |
| PUT | `/api/products/{id}` | Update product |
| DELETE | `/api/products/{id}` | Deactivate product |
| GET | `/api/services` | List active company services |
| POST | `/api/services` | Register service (internal) |
| PUT | `/api/services/{id}` | Update service |
| DELETE | `/api/services/{id}` | Deactivate service |

## Clientes — autoatendimento

| Método | Endpoint | Descrição | Status |
|---|---|---|---|
| POST | `/api/clients/signup` | Client sign-up | ✅ implementado |
| GET | `/api/clients/me` | Authenticated client data | ⏳ pendente |
| PUT | `/api/clients/me` | Update client data | ⏳ pendente |

## Regras de autorização

- `ADMIN` da empresa: gestão completa de usuários e catálogo; é o único perfil que pode criar usuários.
- `USER`: consulta da lista de usuários da matriz; gestão operacional do catálogo (a refinar).
- Client: somente leitura do catálogo e dados próprios.
- Todo acesso a dados da empresa deve ser filtrado pelo `companyId`/`headquartersId` do token — nunca aceitar
  esses IDs do cliente HTTP sem validar contra o token.
- Usuários internos criados via `POST /api/users` sempre nascem com `profile=USER`; o `ADMIN` é criado
  apenas no signup da empresa (`POST /api/auth/signup`).
- O `JwtAuthFilter` popula o `SecurityContext` com `ROLE_CLIENT`/`ROLE_USER` e o `Principal`
  completo em `authentication.getDetails()` — controllers devem lê-lo de lá, nunca do request.
- Enquanto não houver endpoints protegidos implementados, `anyRequest().authenticated()` exige
  JWT válido para qualquer rota fora das listadas como públicas no `SecurityConfig`.
