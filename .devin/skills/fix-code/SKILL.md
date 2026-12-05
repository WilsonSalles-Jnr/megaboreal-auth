---
name: fix-code
description: Corrige um problema no código e atualiza a documentação se necessário
---

# /fix-code

Argumento esperado: `<detalhe do problema e o esperado>`
(ex.: `/fix-code login de cliente retorna 500 quando email não existe; esperado: 401`).

## Procedimento obrigatório

1. **Leia a documentação orientadora:** `AGENTS.md`, `docs/arquitetura/padroes.md` e,
   se envolver API, `docs/api/endpoints.md`.

2. **Reproduza o problema** antes de corrigir: teste manual, teste unitário ou leitura
   cuidadosa do fluxo. Identifique a **causa raiz** — não trate sintomas.

3. **Corrija respeitando a arquitetura hexagonal:**
   - Regras de negócio vão em `domain`/`application`, nunca em controllers ou entities.
   - Não vaze tipos de `infrastructure` para `domain`/`application`.
   - Se o bug for de schema, crie um **novo** changeset Liquibase (nunca edite um já aplicado).

4. **Verifique**: `./mvnw.cmd compile` e `./mvnw.cmd test`. Se possível, escreva um teste
   que falhava antes e passa agora.

5. **Avalie o impacto na documentação** (obrigatório):
   - Se o comportamento corrigido estava documentado errado em `docs/api/endpoints.md`
     (status codes, contratos, regras de autorização), corrija o MD.
   - Se a correção revelar um padrão novo ou mudar convenções, atualize
     `docs/arquitetura/padroes.md`.
   - `docs/projeto/finalidade.md` só se o propósito do sistema for afetado.
   - Se nada documental mudou, diga isso explicitamente na resposta.

## Resposta final

Explique: causa raiz, o que foi alterado (arquivos), como foi verificado e se docs foram atualizados.
