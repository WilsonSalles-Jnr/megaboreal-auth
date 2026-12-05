---
name: create-feat
description: Implementa uma nova feature no projeto seguindo a arquitetura hexagonal e atualizando a documentação
---

# /create-feat

Argumento esperado: `<detalhe da feat>` (ex.: `/create-feat endpoint de listagem de pedidos do cliente`).

## Procedimento obrigatório

1. **Leia a documentação orientadora antes de qualquer ação:**
   - `AGENTS.md`
   - `docs/projeto/finalidade.md` — confirme que a feature faz sentido no domínio
   - `docs/arquitetura/padroes.md` — siga o checklist de feature à risca
   - `docs/api/endpoints.md` — verifique se o endpoint já está especificado

2. **Modele no domínio primeiro** (`domain/model`, `domain/port/in`, `domain/port/out`).
   O domínio não pode ter dependência de Spring/JPA.

3. **Implemente a camada de aplicação** (`application/service`) com os casos de uso.

4. **Implemente os adapters**:
   - Entrada: `infrastructure/adapter/in/web` (controller + DTOs com Bean Validation)
   - Saída: `infrastructure/adapter/out/persistence` (entity, JpaRepository, mapper, adapter)

5. **Schema**: se a feature exigir mudança de banco, crie um novo changeset Liquibase em
   `src/main/resources/db/changelog/changes/` e inclua no `db.changelog-master.yaml`.
   Nunca edite changeset já aplicado. `ddl-auto` é `validate` — entidade e changelog devem bater.

6. **Segurança**: defina autenticação/autorização do endpoint (público, usuário interno ADMIN/USER,
   ou cliente). Senhas sempre BCrypt; nunca exponha `senhaHash` em DTOs.

7. **Verifique**: rode `./mvnw.cmd compile` (JDK 21) e, se houver testes, `./mvnw.cmd test`.

8. **Atualize a documentação** (obrigatório — o código e os docs não podem divergir):
   - `docs/api/endpoints.md` — adicione/ajuste endpoints, DTOs e regras de autorização
   - `docs/projeto/finalidade.md` — se a feature alterar o propósito ou perfis do sistema
   - `docs/arquitetura/padroes.md` — somente se um novo padrão/convenção for introduzido

## Resposta final

Resuma: o que foi criado (arquivos/camadas), mudanças de schema, endpoints afetados e docs atualizados.
