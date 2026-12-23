# Especificação de Endpoints

Documento orientador da API REST. Define convenções e o catálogo de endpoints.
**Status: identidade via Keycloak implementado; matrizes, empresas, membros e convites implementados; catálogo de produtos/serviços, branches e billing pendentes.**

## Modelo de tenancy

- **Matriz** — raiz do tenancy: nome único, dados do contratante e assinatura (plano).
  Todo usuário administrador é vinculado a **uma única matriz** via membership `OWNER`.
- **Organization (empresa)** — pessoa jurídica com CNPJ (`tax_id`), filha de uma matriz.
  A quantidade de empresas é limitada pelo entitlement `organizations.max_active` do plano da matriz.
- **Membership** — vínculo `user ↔ matriz` com roles e permissões. Escopo opcional por empresa
  via `membership_organization_scopes` (vazio = todas as empresas da matriz).
- **Branch** — filial/ponto físico de uma empresa.
- **Plano ≠ role**: limites (`users.max_active`, `organizations.max_active`, `branches.max_active`)
  são *entitlements* da subscription da matriz, nunca permissões de role.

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
- CORS: configurado no `SecurityConfig` via `app.security.cors.allowed-origins`
  (env `CORS_ALLOWED_ORIGINS`, default `http://localhost:3000`). Preflight `OPTIONS`
  é tratado pelo filtro de CORS do Spring Security antes da autenticação.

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
| GET | `/api/me` | `200 MeResponse` | Perfil do usuário autenticado + suas memberships (matriz, status, roles e permissions efetivas). |

### DTOs

- `MeResponse { id, displayName, email, status, memberships[] }`
- `MeResponse.MembershipSummary { membershipId, matrizId, matrizName, status, roles[], permissions[] }`

## Matrizes — `/api/matrizes` ✅ implementado

Controller: `MatrizesController`. Requer JWT válido. A criação é self-service: qualquer usuário
autenticado pode registrar uma matriz e torna-se `OWNER` automaticamente, com subscription em
período trial no `planCode` informado (`BASIC`, `MEDIUM`, `MAX`). `name` é único e deve ser
um slug de navegação: apenas minúsculas, números e hífens simples entre segmentos
(`^[a-z0-9]+(-[a-z0-9]+)*$`, máx. 200) — ex.: `minha-empresa-01`.

| Método | Endpoint | Permissão | Body | Resposta | Descrição |
|---|---|---|---|---|---|
| GET | `/api/matrizes` | — | — | `200 List<MatrizResponse.MembershipView>` | Matrizes das quais o usuário é membro (com roles da membership). |
| POST | `/api/matrizes` | — | `RegisterMatrizRequest` | `201 MatrizResponse` | Cria matriz + subscription trial + membership `OWNER` do criador. |
| PUT | `/api/matrizes/{matrizId}` | `matrizes:update` | `UpdateMatrizRequest` | `200 MatrizResponse` | Atualiza `name` e/ou `status` da matriz. Campos nulos são ignorados. |

### DTOs

- `RegisterMatrizRequest { name*, planCode* }`
- `UpdateMatrizRequest { name?, status? }` — `status` ∈ `EntityStatus` (`ACTIVE`, `INACTIVE`, `SUSPENDED`)
- `MatrizResponse { id, name, status, createdAt, updatedAt }`
- `MatrizResponse.MembershipView { matrizId, matrizName, status, roles[] }`

## Empresas da matriz — `/api/matrizes/{matrizId}/organizations` ✅ implementado

Controller: `MatrizOrganizationsController`. Requer JWT válido **e** permissão avaliada por
`@authorizationService.hasPermission(authentication, '<permission>', matrizId)`.

| Método | Endpoint | Permissão | Body | Resposta | Descrição |
|---|---|---|---|---|---|
| GET | `/api/matrizes/{matrizId}/organizations` | `organizations:read` | — | `200 List<OrganizationResponse>` | Lista empresas (CNPJ) da matriz. |
| POST | `/api/matrizes/{matrizId}/organizations` | `organizations:create` | `RegisterOrganizationRequest` | `201 OrganizationResponse` | Cadastra empresa `ACTIVE` na matriz. `taxId` (CNPJ) é único globalmente; a quantidade é limitada por `organizations.max_active`. CNPJ aceita formato alfanumérico da Receita Federal: 12 posições `[A-Z0-9]` + 2 dígitos verificadores; máscara e pontuação são removidas e letras normalizadas para maiúsculas. |

### DTOs

- `RegisterOrganizationRequest { legalName*, displayName?, taxId? }`
- `OrganizationResponse { id, matrizId, legalName, displayName, taxId, status, createdAt }`

## Minhas empresas — `/api/organizations` ✅ implementado

Controller: `OrganizationsController`. Requer JWT válido (sem permissão específica).

| Método | Endpoint | Resposta | Descrição |
|---|---|---|---|
| GET | `/api/organizations` | `200 List<OrganizationResponse>` | Empresas acessíveis ao usuário, resolvidas via memberships ativas: empresas da matriz quando a membership não tem escopo; apenas as empresas em `membership_organization_scopes` quando há escopo. |

## Membros da matriz — `/api/matrizes/{matrizId}` ✅ implementado

Controller: `MatrizMembersController`. Requer JWT válido **e** permissão avaliada por
`@authorizationService.hasPermission(authentication, '<permission>', matrizId)` — a permissão
é resolvida via roles da membership do usuário naquela matriz (não via claim do token).

| Método | Endpoint | Permissão | Resposta | Descrição |
|---|---|---|---|---|
| GET | `/api/matrizes/{matrizId}/members` | `members:read` | `200 List<MemberResponse>` | Lista memberships da matriz. |
| POST | `/api/matrizes/{matrizId}/invitations` | `members:invite` | `201 InvitationResponse` | Convida e-mail para a matriz com `roleCode` opcional (atalho de matriz única do `POST /api/invitations`). Token de convite enviado por e-mail (stub de log em dev). Limite de assentos = `users.max_active` da subscription da matriz. |
| DELETE | `/api/matrizes/{matrizId}/members/{membershipId}` | `members:remove` | `204` | Revoga a membership (soft — status). Não permite revogar o último `OWNER` ativo. |

### DTOs

- `InviteMemberRequest { email*, roleCode? }`
- `InvitationResponse { id, email, status, roleCode, matrizIds[], expiresAt, createdAt }`
- `MemberResponse { membershipId, userId, displayName, email, status, membershipType, roles[], createdAt }`

## Convites — `/api/invitations` ✅ implementado

Controller: `InvitationsController`. Requer JWT válido.

| Método | Endpoint | Body | Resposta | Descrição |
|---|---|---|---|---|
| GET | `/api/invitations` | — | `200 List<InvitationResponse>` | Lista **todos** os convites (qualquer status) das matrizes em que o usuário tem `members:read`, ordenados por `createdAt` desc. Convites multi-matriz aparecem uma única vez com todos os `matrizIds`. |
| DELETE | `/api/invitations/{invitationId}` | — | `204` | Revoga um convite `PENDING` (status → `REVOKED`, `revokedAt` preenchido). Exige `members:invite` em **todas** as matrizes do convite; idempotente para convites já revogados; `400` se não existir ou não estiver pendente. |
| POST | `/api/invitations` | `InviteMembersRequest` | `201 InvitationResponse` | Convida um e-mail para **várias matrizes** com um único token (`roleCode` único, default `EMPLOYEE`). O convite só inclui as matrizes em que o usuário tem `members:invite` — as demais são ignoradas silenciosamente; se nenhuma for permitida, `403`. Cada matriz passa pelas mesmas validações do convite individual (status `ACTIVE`, subscription `TRIAL`/`ACTIVE`, limite `users.max_active`). Um e-mail é enviado com os nomes das matrizes. |
| POST | `/api/invitations/accept` | `AcceptInvitationRequest` | `200 List<MemberResponse>` | Aceita convite pelo token. Cria/reativa membership em **cada** matriz do convite (matrizes inativas são ignoradas; matrizes onde o usuário já tem membership ativa são puladas). Requer que o e-mail da conta autenticada corresponda ao do convite. |

### DTOs

- `InviteMembersRequest { email*, roleCode?, matrizIds* }` — `matrizIds` não vazio
- `AcceptInvitationRequest { token* }`
- `InvitationResponse { id, email, status, roleCode, matrizIds[], expiresAt, createdAt }`

## Modelo de dados (schema `authentication`)

Todas as tabelas ficam no schema PostgreSQL `authentication` (não `public`), gerenciado por
Liquibase (`ddl-auto=validate`). Modelo conforme `docs/segurança/guia-seguranca-identity-platform-saas.md`:

- `users` (identidade local), `identity_links` (vínculo `iss`+`sub` ↔ `user`)
- `matrizes` (raiz do tenancy: nome único + subscription), `organizations` (empresas/CNPJ, `matriz_id`), `branches`
- `memberships` (+ `membership_roles`, `membership_organization_scopes`, `membership_branch_scopes`),
  `roles`, `permissions`, `role_permissions`
- `plans`, `plan_versions`, `plan_entitlements`, `subscriptions` (`matriz_id`)
- `invitations`, `invitation_matrizes` (`invitation_id` ↔ `matriz_id`: um convite cobre N matrizes), `audit_events` (`organization_id`, `matriz_id`)

## Regras de autorização

- Autorização é por **membership (na matriz) + role → permission**, avaliada no backend a cada request
  (`AuthorizationService`). O JWT não é fonte única de autorização — apenas prova identidade.
- `hasPermission(authentication, permission, matrizId)` — escopo de matriz (members, matrizes, organizations).
- `hasPermissionForOrganization(userId, permission, organizationId)` — escopo de empresa: resolve
  `organization → matriz`, verifica permissão na membership e o escopo de empresas da membership
  (escopo vazio = todas as empresas da matriz).
- Roles seed: `OWNER`, `ORG_ADMIN`, `MANAGER`, `EMPLOYEE`, `VIEWER`, `BILLING_ADMIN`.
- Permissões seed: `organization:*`, `organizations:*` (empresas da matriz), `members:*`,
  `branches:*`, `matrizes:*`, `subscription:*`, `audit:read`, `accounts:*` (financial).
- O criador de uma matriz recebe membership `OWNER` automaticamente.
- Todo acesso a dados deve ser filtrado pelo `matrizId`/`organizationId` do path validado
  contra as memberships do usuário autenticado — nunca confiar em IDs do cliente sem essa checagem.
- Novos endpoints: registrar a permissão necessária no catálogo (`permissions` + `role_permissions`)
  via changeset Liquibase e proteger com `@PreAuthorize` chamando `authorizationService.hasPermission`.
