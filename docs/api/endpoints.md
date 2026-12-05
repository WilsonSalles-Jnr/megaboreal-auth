# Especificação de Endpoints

Documento orientador da API REST. Define convenções e o catálogo de endpoints.
**Status: endpoints de cliente implementados; usuários internos e gestão ainda pendentes.**

## Convenções gerais

- Base path: `/api` — todos os paths, atributos JSON, parâmetros e variáveis em **inglês**
- Formato: JSON (`application/json`), UTF-8
- Autenticação: `Authorization: Bearer <jwt>` (JWT emitido no login, expiração configurável via `JWT_EXPIRATION_MS`)
- Internacionalização: header `Accept-Language` (`en` default, `pt-BR`, `es`); mensagens de erro/sucesso
  são localizadas via `i18n/messages*.properties`
- Erros: corpo JSON `{ "status": <http>, "message": "...", "timestamp": "..." }`;
  erros de validação incluem `fields` com detalhes por campo
- IDs: `Long` sequenciais expostos como número
- Listagens: retornar apenas registros `active = true`, salvo indicação contrária
- Rate limiting: não implementado (pendente)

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
- `AuthResponse { token, type, name, email, companyId }` — `type` is `CLIENT` or `USER`
- `ClientResponse { id, name, email, cpf, phone, emailVerified }` — never exposes `passwordHash` or tokens
- `MessageResponse { message }` — `message` is localized via `Accept-Language`

## Autenticação — internal users ⏳ pendente

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/api/auth/login` | Internal user (company team) login. Body: `{ email, password }`. Returns JWT with profile and `companyId`. |
| POST | `/api/auth/refresh` | Token renewal (if implemented). |

## Internal users — company management

Requires internal user JWT.

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/api/companies/me` | Authenticated user's company data |
| GET | `/api/users` | List company users |
| POST | `/api/users` | Register user in the company (ADMIN) |
| PUT | `/api/users/{id}` | Update user |
| DELETE | `/api/users/{id}` | Deactivate user (soft delete) |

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

- `ADMIN` da empresa: gestão completa de usuários e catálogo.
- `USER`: consulta/gestão operacional do catálogo (a refinar).
- Client: somente leitura do catálogo e dados próprios.
- Todo acesso a dados da empresa deve ser filtrado pelo `companyId` do token — nunca aceitar
  `companyId` do cliente HTTP sem validar contra o token.
- O `JwtAuthFilter` popula o `SecurityContext` com `ROLE_CLIENT`/`ROLE_USER` e o `Principal`
  completo em `authentication.getDetails()` — controllers devem lê-lo de lá, nunca do request.
- Enquanto não houver endpoints protegidos implementados, `anyRequest().authenticated()` exige
  JWT válido para qualquer rota fora das listadas como públicas no `SecurityConfig`.
