# Finalidade do Projeto — authentication (Megaboreal)

## O que é

Serviço de **identidade e autorização** da plataforma **Megaboreal**, alinhado ao
`docs/segurança/guia-seguranca-identity-platform-saas.md`. A plataforma usa o **Keycloak como
IdP central** — esta API **não emite tokens nem gerencia senhas**: é um OAuth2 Resource Server
que valida access tokens OIDC e mantém o modelo de autorização/tenancy local.

Responsabilidades:

1. **Resolução de identidade** — vincula o par `(iss, sub)` do JWT do Keycloak a um `user` local
   via `identity_links` (provisionamento automático no primeiro acesso).
2. **Matrizes, empresas e membros** — `matrizes` são a raiz do tenancy (nome único, contratante,
   assinatura); `organizations` são empresas com CNPJ filhas da matriz; `branches` são filiais.
   `memberships` ligam `user ↔ matriz` com papéis (`OWNER`, `ORG_ADMIN`, `MANAGER`, `EMPLOYEE`,
   `VIEWER`, `BILLING_ADMIN`) e escopo opcional por empresa (`membership_organization_scopes`).
3. **Autorização por permissão** — roles da membership concedem permissions
   (`members:invite`, `organizations:create`, `branches:*`, `subscription:*`...), avaliadas no
   backend a cada request. O JWT prova identidade; a autorização é sempre resolvida no banco.
4. **Planos e assinaturas** — `plans`/`plan_versions`/`plan_entitlements`/`subscriptions`.
   A subscription é **da matriz** (uma fatura). Limites de uso (`users.max_active`,
   `organizations.max_active`, `branches.max_active`) são *entitlements* — **plano ≠ role**.
5. **Convites** — convite por e-mail com token opaco (hash SHA-256 em repouso) para associar
   novos usuários a matrizes.
6. **Auditoria** — `audit_events` registra ações sensíveis.

## Perfis de usuário

| Perfil | Origem | Acesso |
|---|---|---|
| Roles de matriz (`OWNER`...`BILLING_ADMIN`) | `membership_roles` por `membership` (user↔matriz) | Escopo da matriz correspondente, com filtro opcional por empresa |
| Usuário autenticado (qualquer `sub` do Keycloak) | `identity_links` → `users` | `/api/me`, `/api/matrizes`, `/api/organizations` |

## Stack

- Java 21, Spring Boot 4.2, Maven (`mvnw`)
- PostgreSQL + Liquibase (schema `authentication`, versionado em `src/main/resources/db/changelog/`)
- Spring Security OAuth2 Resource Server (JWKS do Keycloak, validação de `iss`/`aud`)
- Lombok

## Contexto de negócio

O Keycloak centraliza autenticação (login, MFA, senhas, sessões). Esta API é a fonte de verdade
de **autorização e tenancy**: quem pode o quê, em qual matriz/empresa, sob qual plano.
Novos critérios de negócio são adicionados incrementalmente — sempre implementar seguindo os
padrões documentados em `docs/arquitetura/padroes.md` e as regras do guia de segurança.
