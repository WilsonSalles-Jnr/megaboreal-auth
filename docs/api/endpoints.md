# Especificação de Endpoints

Documento orientador da API REST. Define convenções e o catálogo de endpoints.
**Status: identidade via Keycloak implementado; organizações, membros e convites implementados; catálogo de produtos/serviços e billing pendentes.**

## Convenções gerais

- Base path: `/api` — todos os paths, atributos JSON, parâmetros e variáveis em **inglês**
- Formato: JSON (`application/json`), UTF-8
- Autenticação: `Authorization: Bearer <jwt>` — **access token emitido pelo Keycloak** (OIDC).
  Esta API **não emite tokens nem autentica senhas**: é um OAuth2 Resource Server.
- IDs: `UUID` expostos como string
- Internacionalização: header `Accept-Language` (`en` default, `pt-BR`, `es`); mensagens de erro
  são localizadas via `i18n/messages*.properties`
- Erros: corpo JSON `{ "status": <http>, "message": "...", "timestamp": "..." }`;
  erros de validação incluem `fields` com detalhes por campo
- Listagens: retornar apenas registros ativos, salvo indicação contrária
- Rate limiting: não implementado (pendente)

## Autenticação — Resource Server OIDC ✅ implementado

Configuração em `SecurityConfig` + `JwtDecoderConfig` (`infrastructure/adapter/in/security`):

- JWKS do emissor configurado via `app.security.oidc` (`OIDC_ISSUER_URI` ou `OIDC_JWK_SET_URI` —
  pelo menos um é obrigatório; sem configuração o app falha no startup).
- Validação de `iss` (issuer) e, quando `JWT_AUDIENCE` está definido, do claim `aud`
  (`AudienceValidator`). Vazio = audience não enforceada (dev).
- Sessões stateless, CSRF desabilitado, **deny-by-default**: `anyRequest().authenticated()`.
- Resolução de identidade: o `IdentityContextService` resolve o usuário local a partir do par
  `(iss, sub)` do JWT via tabela `identity_links`. Se não existir link, o usuário é provisionado
  automaticamente (`users` + `identity_links`) com dados do token (`email`, `name`).

## Identidade — `/api` ✅ implementado

Controller: `IdentityController`. Requer JWT válido.

| Método | Endpoint | Resposta | Descrição |
|---|---|---|---|
| GET | `/api/me` | `200 MeResponse` | Perfil do usuário autenticado + suas memberships (organização, status, roles e permissions efetivas). |

### DTOs

- `MeResponse { id, displayName, email, status, memberships[] }`
- `MeResponse.MembershipSummary { membershipId, organizationId, organizationName, status, roles[], permissions[] }`

## Organizações — `/api/organizations` ✅ implementado

Controller: `OrganizationsController`. Requer JWT válido.

| Método | Endpoint | Body | Resposta | Descrição |
|---|---|---|---|---|
| GET | `/api/organizations` | — | `200 List<MembershipView>` | Organizações das quais o usuário é membro (com roles da membership). |
| POST | `/api/organizations` | `RegisterOrganizationRequest` | `201 OrganizationResponse` | Registra organização + membership `OWNER` do criador, com subscription no plano informado. `planCode` deve existir (`BASIC`, `MEDIUM`, `MAX`). |

### DTOs

- `RegisterOrganizationRequest { legalName*, displayName?, taxId?, planCode* }`
- `OrganizationResponse { id, legalName, displayName, taxId, status, createdAt }`
- `OrganizationResponse.MembershipView { organizationId, organizationName, status, roles[] }`

## Membros da organização — `/api/organizations/{organizationId}` ✅ implementado

Controller: `OrganizationMembersController`. Requer JWT válido **e** permissão avaliada por
`@authorizationService.hasPermission(authentication, '<permission>', organizationId)` — a permissão
é resolvida via roles da membership do usuário naquela organização (não via claim do token).

| Método | Endpoint | Permissão | Resposta | Descrição |
|---|---|---|---|---|
| GET | `/api/organizations/{organizationId}/members` | `members:read` | `200 List<MemberResponse>` | Lista memberships da organização. |
| POST | `/api/organizations/{organizationId}/invitations` | `members:invite` | `201 InvitationResponse` | Convida e-mail para a organização com `roleCode` opcional. Token de convite enviado por e-mail (stub de log em dev). |
| DELETE | `/api/organizations/{organizationId}/members/{membershipId}` | `members:remove` | `204` | Revoga a membership (soft — status). |

### DTOs

- `InviteMemberRequest { email*, roleCode? }`
- `InvitationResponse { id, email, status, expiresAt }`
- `MemberResponse { membershipId, userId, displayName, email, status, membershipType, roles[], createdAt }`

## Convites — `/api/invitations` ✅ implementado

Controller: `InvitationsController`.

| Método | Endpoint | Body | Resposta | Descrição |
|---|---|---|---|---|
| POST | `/api/invitations/accept` | `AcceptInvitationRequest` | `200 MemberResponse` | Aceita convite pelo token. Cria/associa membership conforme o e-mail do usuário autenticado. |

### DTOs

- `AcceptInvitationRequest { token* }`

## Modelo de dados (schema `authentication`)

Todas as tabelas ficam no schema PostgreSQL `authentication` (não `public`), gerenciado por
Liquibase (`ddl-auto=validate`). Modelo conforme `docs/segurança/guia-seguranca-identity-platform-saas.md`:

- `users` (identidade local), `identity_links` (vínculo `iss`+`sub` ↔ `user`)
- `organizations`, `branches`, `tenants`
- `memberships` (+ `membership_roles`), `roles`, `permissions`, `role_permissions`
- `plans`, `plan_versions`, `plan_entitlements`, `subscriptions`
- `invitations`, `audit_events`

**Regra do guia:** plano ≠ role. Limites de uso (ex.: `users.max_active`, `branches.max_active`)
são *entitlements* da subscription, não permissões de role.

## Regras de autorização

- Autorização é por **membership + role → permission**, avaliada no backend a cada request
  (`AuthorizationService`). O JWT não é fonte única de autorização — apenas prova identidade.
- Roles seed: `OWNER`, `ORG_ADMIN`, `MANAGER`, `EMPLOYEE`, `VIEWER`, `BILLING_ADMIN`.
- Permissões seed: `organization:*`, `members:*`, `branches:*`, `subscription:*`, `audit:read`, `accounts:*` (financial).
- O criador de uma organização recebe membership `OWNER` automaticamente.
- Todo acesso a dados de organização deve ser filtrado pelo `organizationId` do path validado
  contra as memberships do usuário autenticado — nunca confiar em IDs do cliente sem essa checagem.
- Novos endpoints: registrar a permissão necessária no catálogo (`permissions` + `role_permissions`)
  via changeset Liquibase e proteger com `@PreAuthorize` chamando `authorizationService.hasPermission`.
