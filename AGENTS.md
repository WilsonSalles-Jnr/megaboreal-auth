# Orientação para Agentes

Antes de qualquer alteração neste repositório, leia:

- `docs/projeto/finalidade.md` — o que o sistema faz e os perfis de usuário
- `docs/arquitetura/padroes.md` — arquitetura hexagonal, convenções e checklist de features
- `docs/api/endpoints.md` — especificação da API REST (contratos e autorização)

Regras rápidas:

- Java 21; build com `./mvnw.cmd` (defina `JAVA_HOME` para JDK 21).
- Arquitetura hexagonal obrigatória: domínio puro, portas em `domain/port`, adapters em `infrastructure/adapter`.
- Schema só muda via Liquibase (`src/main/resources/db/changelog/`).
- Senhas sempre BCrypt; JWT stateless; nunca expor `senhaHash` em DTOs.
