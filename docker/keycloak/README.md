# Keycloak — login externo do jwt-project

Integração de **login externo (OIDC)** via Keycloak, **exclusiva deste projeto**. Foi adotada a
abordagem **multi-issuer**: o login local (usuário/senha do `auth-service`) **continua funcionando**
e, em paralelo, o usuário pode entrar com o Keycloak. Os resource servers (`crud-service` e
`integration-service`) passam a aceitar tokens dos **dois emissores**.

```
                         ┌─────────────────────────────┐
  login local  ────────► │ auth-service (8081)         │  iss = "auth-service"
  (admin/admin)          │ emite JWT RS256 + JWKS      │  roles: ["ROLE_ADMIN", ...]
                         └─────────────┬───────────────┘
                                       │ token
  login externo ─────►  Keycloak (8180)│  iss = ".../realms/jwt-realm"
  (kc-admin/…)          realm jwt-realm│  realm_access.roles: ["ADMIN", ...]
                                       ▼
                         ┌─────────────────────────────────────────────┐
                         │ crud-service (8082) / integration-service    │
                         │ Resource Server MULTI-ISSUER                 │
                         │ escolhe o decoder pela claim `iss`           │
                         │  • auth-service → claim "roles" (sem prefixo)│
                         │  • keycloak     → realm_access.roles → ROLE_ │
                         └─────────────────────────────────────────────┘
```

## Subir o Keycloak

```bash
cd jwt-project/docker/keycloak
docker compose up -d
```

- **Admin console**: http://localhost:8180 (`admin` / `admin`)
- **Issuer (OIDC)**: `http://localhost:8180/realms/jwt-realm`
- Tem **PostgreSQL próprio interno** (não usa seu Postgres `5432`, para não conflitar com o `jwtdb`).

O realm `jwt-realm` é importado no startup, já com:
- Client público **`jwt-frontend`** (Authorization Code + PKCE S256, redirect para `http://localhost:9000/*`).
- Roles de realm **`ADMIN`** e **`USER`**.
- Usuários de teste:
  - **`kc-admin` / `kc-admin`** → roles `ADMIN`, `USER`
  - **`kc-user` / `kc-user`** → role `USER`

## Como funciona a integração

### Backend (resource servers multi-issuer)
`crud-service` e `integration-service` usam um `JwtIssuerAuthenticationManagerResolver` que
seleciona o validador pela claim `iss`:

- **auth-service** (`iss = auth-service`): valida pela JWKS do auth-service; a claim `roles` já vem
  como `ROLE_ADMIN`/`ROLE_USER`.
- **Keycloak** (`iss = http://localhost:8180/realms/jwt-realm`): valida pela JWKS do Keycloak; lê
  `realm_access.roles` e prefixa com `ROLE_` (então `hasRole('ADMIN')` funciona igual).

Config nos `application.yml` (com defaults, sobrescrevíveis por env):

```yaml
auth:
  issuer:   auth-service
  jwks-uri: http://localhost:8081/.well-known/jwks.json
keycloak:
  issuer-uri: http://localhost:8180/realms/jwt-realm
  jwks-uri:   http://localhost:8180/realms/jwt-realm/protocol/openid-connect/certs
```

> Os decoders usam `withJwkSetUri` (lazy): os serviços **sobem mesmo com o Keycloak desligado**;
> só a validação de tokens do Keycloak exige que ele esteja no ar.

### Frontend (Quasar) — híbrido
- Novo botão **"Entrar com Keycloak"** na tela de login (`LoginPage.vue`), além do formulário local.
- `keycloak-js` (`src/services/keycloak.ts`) faz o fluxo OIDC; o boot `src/boot/keycloak.ts`
  inicializa e, ao retornar do login, grava a sessão com `authProvider: 'keycloak'`.
- O interceptor de refresh (`src/boot/axios.ts`) ramifica por provedor: Keycloak usa
  `keycloak.updateToken()`; local usa `/auth/refresh`.
- O logout (`MainLayout.vue`) também ramifica: Keycloak encerra a sessão no IdP.

Variáveis do frontend (em `quasar.config.ts`, com defaults):
```
KEYCLOAK_URL=http://localhost:8180
KEYCLOAK_REALM=jwt-realm
KEYCLOAK_CLIENT_ID=jwt-frontend
```

## Subir tudo para testar (ordem sugerida)

```bash
# 1) seu Postgres do host já rodando em 5432 (jwtdb)
# 2) Keycloak
cd jwt-project/docker/keycloak && docker compose up -d

# 3) backends (cada um em um terminal)
cd jwt-project/auth-service        && mvn spring-boot:run
cd jwt-project/crud-service        && mvn spring-boot:run
cd jwt-project/integration-service && mvn spring-boot:run

# 4) frontend
cd jwt-project/frontend && npm install && npm run dev   # http://localhost:9000
```

### Teste manual rápido
1. Acesse http://localhost:9000 → **Entrar com Keycloak** → login `kc-admin` / `kc-admin`.
2. Volta autenticado; a navbar mostra `kc-admin` e o menu **Importação CSV** aparece (role ADMIN).
3. As telas de Usuários/Perfis chamam o `crud-service` (8082) com o token do Keycloak — funcionam
   porque o resource server agora aceita esse emissor.
4. Faça logout e entre com **admin / admin** (login local) para confirmar que os dois caminhos coexistem.

## Pontos de aprendizado

- **Resource server multi-issuer** com `JwtIssuerAuthenticationManagerResolver`.
- Diferença de **mapeamento de roles**: claim plana `roles` (interno) vs. `realm_access.roles` (Keycloak).
- **OIDC Authorization Code + PKCE** numa SPA com `keycloak-js`.
- Coexistência de **dois provedores de identidade** no mesmo app (híbrido).
