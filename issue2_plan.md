## Contexto
Esta API é o serviço central de autenticação de um SaaS whitelabel: ela emite os tokens JWT que serão consumidos pelas demais APIs da plataforma.

## Ideia
Expor um endpoint público `GET /.well-known/jwks.json` com a chave pública (JWKS) usada para assinar os tokens. Assim, cada API consumidora valida o JWT localmente (assinatura + expiração) sem precisar chamar esta API a cada request — escala horizontal e baixa latência.

## Pontos a avaliar
- Suporte a rotação de chaves (kid no header do JWT)
- Cache/CDN do JWKS
- Manter compatibilidade com os claims atuais (type, id, name, email, companyId, headquartersId, profile)

---

## Plano de implementação

### 0. Pré-requisito: migração HS256 → chave assimétrica
Hoje o JWT é assinado com HS256 (`JwtTokenServiceAdapter` usa `Keys.hmacShaKeyFor(jwt.secret)`). JWKS exige criptografia assimétrica — **não é possível publicar segredo HMAC**.

- Migrar assinatura para **RS256** (ou ES256) com par de chaves RSA.
- Carregar o par via configuração/variáveis de ambiente (`JWT_PRIVATE_KEY`, `JWT_PUBLIC_KEY` ou caminho de keystore) — nunca no Liquibase nem hardcoded.
- Manter `jwt.secret` apenas como fallback temporário durante a transição, se necessário.

### 1. Rotação de chaves (`kid`)
- Adicionar `kid` (Key ID) no header do JWT (`Jwts.builder().keyId(kid)`).
- Manter **conjunto de chaves** (current + anteriores): o JWKS publica todas as chaves públicas (`kty`, `kid`, `use: "sig"`, `alg`, `n`, `e`); a assinatura usa sempre a chave *current*.
- **Ordem da rotação**: publicar a nova chave pública no JWKS *antes* de assinar com ela — consumidores cacheiam o JWKS.
- Janela de overlap: manter chaves antigas no JWKS até que todos os tokens emitidos com elas expirem. **Atenção: `jwt.expiration-ms` atual é 24h** — avaliar reduzir para 15–60min (+ refresh) ou aceitar rotação lenta.
- Resolver do JWKS a partir das chaves configuradas (domínio: porta `PublicKeyProvider`/`KeySetProvider`; infra: adapter que lê config/keystore).

### 2. Endpoint `GET /.well-known/jwks.json`
- Controller público em `infrastructure/adapter/in/web` (ex.: `JwksController`), **fora do base path `/api`** — confirmar path exato e ajustar `SecurityConfig` com `permitAll` para `/.well-known/jwks.json`.
- Resposta: `{"keys":[{kty,kid,use,alg,n,e,...}]}` — montar manualmente a partir da `RSAPublicKey` (jjwt não gera JWKS pronto).
- Headers: `Content-Type: application/json`, `Cache-Control: public, max-age=300` + `ETag`/`Last-Modified`.
- Convenção para consumidores (documentar em `docs/api/endpoints.md`): cachear JWKS por `kid`; refazer fetch apenas quando chegar token com `kid` desconhecido.

### 3. Compatibilidade de claims
- Manter **exatamente** os claims atuais: `type`, `id`, `name`, `email` (sub), `companyId`, `headquartersId`, `profile`.
- Adicionar `iss` (ex.: `megaboreal-auth`) — barato e facilita validação nas APIs consumidoras. Avaliar `aud` se fizer sentido.
- **Requisito de segurança para consumidores** (documentar): fixar algoritmo esperado (RS256/ES256), rejeitar `alg=none` e prevenir *algorithm confusion* (não aceitar HS256 usando a chave pública como segredo HMAC).

### 4. Arquitetura e docs
- Hexagonal: domínio define porta de obtenção de chave pública/JWKS; adapter de saída lê keystore/config; controller só serializa.
- Atualizar `docs/api/endpoints.md` (novo endpoint público + convenções de consumo do JWKS).
- Testes: unitários do adapter (emissão com kid, JWKS contém só chaves públicas) + integração do endpoint (200, JSON válido, sem dados sensíveis).
- Postman: collection `Issue 2 - JWKS endpoint` no workspace `megaboreal` + request no `auth-smoke-test` (`GET /.well-known/jwks.json` → 200).

### 5. Critérios de aceite
- [x] `GET /.well-known/jwks.json` retorna 200 público com JWKS válido (só chaves públicas).
- [x] JWTs emitidos usam RS256 com `kid`; tokens antigos HS256 deixam de ser emitidos após a migração (definir estratégia de corte).
- [x] Login e endpoints protegidos existentes continuam funcionando (smoke test Postman verde).
- [x] Claims inalterados + `iss` adicionado.
- [x] Docs e collections Postman atualizados.
