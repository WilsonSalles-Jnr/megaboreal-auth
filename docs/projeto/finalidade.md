# Finalidade do Projeto — authentication (Megaboreal)

## O que é

Serviço de autenticação e identidade da plataforma **Megaboreal**, responsável por:

1. **Gestão de empresas (matriz)** — cadastro de empresas com múltiplos usuários internos vinculados.
2. **Autenticação de usuários internos** — equipe da empresa acessa o sistema via JWT stateless.
3. **Autenticação de clientes** — clientes externos da empresa acessam produtos e serviços oferecidos.
   Inclui ciclo de vida de conta B2C: cadastro, verificação de e-mail por token, login JWT e
   recuperação/redefinição de senha por token.
4. **Catálogo por empresa** — produtos e serviços pertencem a uma empresa (matriz) e são consumidos pelos clientes.

## Perfis de usuário

| Perfil | Origem | Acesso |
|---|---|---|
| `ADMIN` / `USER` (`UserProfile`) | Tabela `users`, vinculados a uma `company` | Painel interno da empresa |
| Client (`type=CLIENT` no JWT) | Tabela `clients`, independente de empresa | Catálogo de produtos/serviços |

## Stack

- Java 21, Spring Boot 4.2, Maven (`mvnw`)
- PostgreSQL + Liquibase (schema versionado em `src/main/resources/db/changelog/`)
- Spring Security + JWT (stateless)
- Lombok

## Contexto de negócio

O sistema é a porta de entrada da plataforma Megaboreal: uma empresa (matriz) cadastra seus produtos e
serviços, sua equipe interna gerencia o catálogo, e clientes externos autenticados consomem esse catálogo.
Novos critérios de negócio são adicionados incrementalmente — sempre implementar seguindo os padrões
documentados em `docs/arquitetura/padroes.md`.
