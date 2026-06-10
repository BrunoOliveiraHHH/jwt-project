# JWT Project — Documentação completa

Este repositório contém **quatro projetos independentes** que, juntos, formam um ecossistema de
autenticação baseado em JWT, construído em torno de **três entidades**: **Usuário**, **Perfil** e
**Token**. Os quatro projetos são:

1. `auth-service` — serviço de autenticação. Recebe login/senha, valida contra o banco e **emite
   tokens JWT** assinados com RSA (RS256). Também expõe a chave pública (JWKS) e cuida dos refresh
   tokens.
2. `crud-service` — serviço de CRUD. É o **dono do schema do banco** (cria as tabelas via Flyway) e
   expõe operações de criação/leitura/atualização/remoção das três entidades.
3. `integration-service` — serviço de integração. **Importa usuários a partir de um arquivo CSV**,
   gravando os registros diretamente no banco.
4. `frontend` — aplicação web em Quasar (Vue 3 + TypeScript) com tela de login e telas de CRUD e de
   importação.

Os três serviços de backend são aplicações **Spring Boot 4.0.6** rodando em **Java 21**, construídas
com **Maven**. O frontend é uma SPA **Quasar v2** (Vue 3) escrita em **TypeScript**, servida pelo
Vite. Todos compartilham **um único banco PostgreSQL** chamado `jwtdb`.

---

## Sumário

- [1. Pré-requisitos](#1-pré-requisitos)
- [2. Topologia: portas, URLs e quem fala com quem](#2-topologia-portas-urls-e-quem-fala-com-quem)
- [3. Banco de dados: modelo completo](#3-banco-de-dados-modelo-completo)
- [4. Como o JWT funciona aqui (RS256 + JWKS)](#4-como-o-jwt-funciona-aqui-rs256--jwks)
- [5. auth-service em detalhe](#5-auth-service-em-detalhe)
- [6. crud-service em detalhe](#6-crud-service-em-detalhe)
- [7. integration-service em detalhe](#7-integration-service-em-detalhe)
- [8. frontend em detalhe](#8-frontend-em-detalhe)
- [9. Fluxos completos, passo a passo](#9-fluxos-completos-passo-a-passo)
- [10. Configuração e variáveis de ambiente](#10-configuração-e-variáveis-de-ambiente)
- [11. Como rodar tudo, na ordem correta](#11-como-rodar-tudo-na-ordem-correta)
- [12. Verificação ponta a ponta com curl](#12-verificação-ponta-a-ponta-com-curl)
- [13. Decisões de projeto e por quê](#13-decisões-de-projeto-e-por-quê)
- [14. Solução de problemas](#14-solução-de-problemas)

---

## 1. Pré-requisitos

Para compilar e rodar, você precisa de:

- **Java 21** (JDK). Os `pom.xml` declaram `<java.version>21</java.version>`.
- **Maven 3.9+**. Usado para compilar e rodar os backends (`mvn spring-boot:run`).
- **Node.js 18 ou superior** (testado com Node 24). Necessário para o frontend.
- **PostgreSQL** acessível em `localhost:5432`, com um usuário `postgres` de senha `postgres` (esses
  são os valores padrão usados nos `application.yml`; veja a seção 10 para mudar).
- Um **database chamado `jwtdb`** criado nesse PostgreSQL. As tabelas dentro dele são criadas
  automaticamente pelo `crud-service` (você **não** cria as tabelas manualmente). Para criar só o
  database:
  ```sql
  CREATE DATABASE jwtdb;
  ```

---

## 2. Topologia: portas, URLs e quem fala com quem

| Projeto                | Porta | Tipo                              | Acessa o banco? |
|------------------------|-------|-----------------------------------|-----------------|
| `frontend`             | 9000  | SPA Quasar (Vite dev server)      | Não (só HTTP)   |
| `auth-service`         | 8081  | Spring Boot (emissor de JWT)      | Sim (leitura de usuário/perfil, escrita de token) |
| `crud-service`         | 8082  | Spring Boot (resource server)     | Sim (dono do schema, leitura/escrita) |
| `integration-service`  | 8083  | Spring Boot (resource server)     | Sim (escrita direta via JDBC)   |

Quem chama quem:

- O **navegador** (frontend em `localhost:9000`) chama:
  - `auth-service` (`localhost:8081`) para `login`, `refresh` e `logout`.
  - `crud-service` (`localhost:8082`) para listar/criar/editar/remover usuários e perfis.
  - `integration-service` (`localhost:8083`) para importar o CSV.
- O **crud-service** e o **integration-service** chamam o **auth-service** em
  `GET http://localhost:8081/.well-known/jwks.json` para baixar a **chave pública** e, com ela,
  **validar a assinatura** dos tokens JWT que recebem. Essa chamada é feita pela própria
  infraestrutura do Spring Security (resource server), de forma transparente e com cache.
- Os três serviços de backend abrem conexão com o **mesmo PostgreSQL** (`jwtdb`).

Como o `frontend` (origem `http://localhost:9000`) e os backends estão em portas diferentes, o
navegador trata isso como **cross-origin**. Por isso os três backends têm **CORS** liberado para
`http://localhost:9000` (veja as classes `CorsConfig` de cada serviço).

---

## 3. Banco de dados: modelo completo

O schema é criado pelo `crud-service` usando **Flyway** (migrações versionadas em SQL). As migrações
ficam em `crud-service/src/main/resources/db/migration/` e rodam automaticamente quando o
`crud-service` sobe.

### 3.1 Migração `V1__schema.sql`

Cria quatro objetos: `perfil`, `usuario`, `usuario_perfil` (tabela de junção) e `token`.

**Tabela `perfil`** — representa um papel/perfil de acesso (ex.: `ADMIN`, `USER`).

| Coluna     | Tipo          | Restrições                          | Significado                       |
|------------|---------------|-------------------------------------|-----------------------------------|
| `id`       | `BIGSERIAL`   | `PRIMARY KEY`                       | Identificador autoincremento      |
| `nome`     | `VARCHAR(50)` | `NOT NULL`, `UNIQUE`                | Nome do perfil (ex.: `ADMIN`)     |
| `descricao`| `VARCHAR(255)`| —                                   | Descrição livre                   |

**Tabela `usuario`** — representa uma pessoa que faz login.

| Coluna      | Tipo           | Restrições                                | Significado                                  |
|-------------|----------------|-------------------------------------------|----------------------------------------------|
| `id`        | `BIGSERIAL`    | `PRIMARY KEY`                             | Identificador autoincremento                 |
| `login`     | `VARCHAR(100)` | `NOT NULL`, `UNIQUE`                       | Nome de login                                |
| `senha`     | `VARCHAR(100)` | `NOT NULL`                                | Hash **BCrypt** da senha (nunca texto puro)  |
| `nome`      | `VARCHAR(150)` | `NOT NULL`                                | Nome completo                                |
| `email`     | `VARCHAR(150)` | —                                         | E-mail                                       |
| `ativo`     | `BOOLEAN`      | `NOT NULL DEFAULT TRUE`                    | Se `false`, o login é recusado               |
| `criado_em` | `TIMESTAMP`    | `NOT NULL DEFAULT now()`                  | Data de criação                              |

**Tabela `usuario_perfil`** — junção N:N entre `usuario` e `perfil` (um usuário tem vários perfis e
um perfil pertence a vários usuários).

| Coluna       | Tipo     | Restrições                                                   |
|--------------|----------|-------------------------------------------------------------|
| `usuario_id` | `BIGINT` | `NOT NULL`, FK → `usuario(id)` com `ON DELETE CASCADE`       |
| `perfil_id`  | `BIGINT` | `NOT NULL`, FK → `perfil(id)` com `ON DELETE CASCADE`        |
|              |          | `PRIMARY KEY (usuario_id, perfil_id)`                        |

**Tabela `token`** — guarda os **refresh tokens** emitidos pelo `auth-service` (o access token JWT
**não** é guardado no banco; só o refresh token é).

| Coluna       | Tipo           | Restrições                          | Significado                                            |
|--------------|----------------|-------------------------------------|--------------------------------------------------------|
| `id`         | `BIGSERIAL`    | `PRIMARY KEY`                       | Identificador                                          |
| `usuario_id` | `BIGINT`       | `NOT NULL`, FK → `usuario(id)` CASCADE | Dono do token                                       |
| `tipo`       | `VARCHAR(20)`  | `NOT NULL DEFAULT 'REFRESH'`        | Tipo do token (aqui sempre `REFRESH`)                  |
| `token_hash` | `VARCHAR(255)` | `NOT NULL`, `UNIQUE`                | **Hash SHA-256** do refresh token (o valor cru nunca é salvo) |
| `expira_em`  | `TIMESTAMP`    | `NOT NULL`                          | Quando o refresh token expira                          |
| `revogado`   | `BOOLEAN`      | `NOT NULL DEFAULT FALSE`            | Marcado `true` ao fazer logout ou ao rotacionar        |
| `criado_em`  | `TIMESTAMP`    | `NOT NULL DEFAULT now()`            | Data de criação                                        |

Índices criados: `idx_token_usuario` em `token(usuario_id)` e `idx_token_hash` em `token(token_hash)`.

### 3.2 Migração `V2__seed_perfis.sql`

Insere os dois perfis básicos, de forma idempotente (`ON CONFLICT (nome) DO NOTHING`):

```sql
INSERT INTO perfil (nome, descricao) VALUES
    ('ADMIN', 'Administrador do sistema'),
    ('USER',  'Usuario padrao')
ON CONFLICT (nome) DO NOTHING;
```

### 3.3 Usuário administrador inicial

O usuário `admin` **não** é criado por SQL (porque a senha precisa ser gerada com BCrypt em tempo de
execução). Ele é criado pela classe `DataInitializer` do `crud-service`, que roda logo após o
serviço subir:

- Se já existe um usuário com login `admin`, não faz nada.
- Caso contrário, garante que o perfil `ADMIN` exista, cria o usuário `admin` com:
  - `login` = `admin`
  - `senha` = BCrypt de `admin`
  - `nome` = `Administrador`
  - `email` = `admin@local.dev`
  - `ativo` = `true`
  - perfil `ADMIN` vinculado.

Ou seja, depois de subir o `crud-service` pela primeira vez, você já consegue logar com
**`admin` / `admin`**.

---

## 4. Como o JWT funciona aqui (RS256 + JWKS)

A escolha foi **assinatura assimétrica RS256**:

- O `auth-service` tem um **par de chaves RSA** (privada + pública). A chave **privada** assina os
  access tokens; só o `auth-service` a possui.
- A chave **pública** é publicada num endpoint padrão chamado **JWKS** (JSON Web Key Set), em
  `GET /.well-known/jwks.json`. Qualquer serviço pode baixar essa chave pública para **verificar** a
  assinatura de um token, mas **ninguém além do auth-service consegue assinar** um token novo.

O par de chaves é gerado **em memória, no startup** do `auth-service` (classe `KeyConfig`), com
`keyID` (`kid`) igual a `auth-key-1`. Como é gerado a cada inicialização, **reiniciar o
auth-service invalida os tokens emitidos antes** (adequado para desenvolvimento; em produção a chave
deve ser persistida — veja a seção 13).

Dois tipos de token convivem no sistema:

1. **Access token (JWT)** — curto (15 minutos por padrão). É o que vai no cabeçalho
   `Authorization: Bearer ...` em toda chamada ao `crud-service` e ao `integration-service`. É
   **stateless**: os resource servers validam só pela assinatura e pela data de expiração, sem
   consultar o banco.
2. **Refresh token (opaco)** — longo (14 dias por padrão). **Não é um JWT**; é uma string aleatória.
   O `auth-service` guarda apenas o **hash SHA-256** dele na tabela `token`. Serve para obter um novo
   access token sem pedir login/senha de novo.

Conteúdo (claims) do access token, gerado em `JwtService.gerarAccessToken`:

| Claim   | Origem                                            | Exemplo                  |
|---------|---------------------------------------------------|--------------------------|
| `iss`   | `jwt.issuer` (config)                             | `auth-service`           |
| `sub`   | login do usuário                                  | `admin`                  |
| `uid`   | id numérico do usuário                            | `1`                      |
| `nome`  | nome do usuário                                   | `Administrador`          |
| `roles` | lista de perfis **com prefixo `ROLE_`**           | `["ROLE_ADMIN"]`         |
| `iat`   | instante de emissão                               | (timestamp)              |
| `exp`   | instante de expiração (`iat` + TTL do access)     | (timestamp)              |
| `jti`   | id único do token (UUID)                          | (uuid)                   |

No cabeçalho do JWT vão o algoritmo `RS256`, o tipo `JWT` e o `kid` `auth-key-1`.

Por que `roles` já vem com prefixo `ROLE_`? Porque, nos resource servers (`crud-service` e
`integration-service`), o conversor de autoridades (`JwtGrantedAuthoritiesConverter`) está
configurado para ler a claim `roles` **sem adicionar prefixo** (`setAuthorityPrefix("")`). Assim, o
valor `ROLE_ADMIN` que veio no token vira a authority `ROLE_ADMIN`, e a anotação
`@PreAuthorize("hasRole('ADMIN')")` (que internamente procura por `ROLE_ADMIN`) funciona
corretamente.

---

## 5. auth-service em detalhe

**Porta:** 8081. **Pacote base:** `com.example.auth`.

### 5.1 Dependências (`pom.xml`)

- `spring-boot-starter-web` — REST.
- `spring-boot-starter-data-jpa` — leitura de usuário/perfil e escrita de token.
- `spring-boot-starter-validation` — validação dos corpos de requisição.
- `spring-boot-starter-security` — segurança (e o `BCryptPasswordEncoder`).
- `com.nimbusds:nimbus-jose-jwt:9.40` — geração/assinatura do JWT e construção do JWKS.
- `org.postgresql:postgresql` — driver do banco (runtime).

### 5.2 Configuração (`application.yml`)

- `server.port: 8081`
- `spring.datasource` → `jdbc:postgresql://localhost:5432/jwtdb`, usuário/senha `postgres`.
- `spring.jpa.hibernate.ddl-auto: none` → o `auth-service` **não cria nem altera** o schema (quem faz
  isso é o `crud-service`).
- `spring.jpa.open-in-view: false`.
- `jwt.issuer: auth-service` → vai na claim `iss`.
- `jwt.access-token-ttl: 900` → 900 segundos = 15 minutos de validade do access token.
- `jwt.refresh-token-ttl: 1209600` → 1.209.600 segundos = 14 dias de validade do refresh token.

### 5.3 Entidades JPA

- `Usuario` — mapeia a tabela `usuario` (campos `id`, `login`, `senha`, `nome`, `ativo` e a relação
  `@ManyToMany` `perfis`, carregada `EAGER`). É usado apenas para **ler** no login. Não tem
  `@GeneratedValue` no `id` porque não insere usuários.
- `Perfil` — mapeia `perfil` (`id`, `nome`).
- `Token` — mapeia `token`, com `@GeneratedValue(IDENTITY)` no `id` porque o `auth-service`
  **insere** refresh tokens.

### 5.4 Repositórios

- `UsuarioRepository.findByLogin(String)` — busca o usuário pelo login.
- `TokenRepository.findByTokenHash(String)` — busca o refresh token pelo hash.

### 5.5 Geração das chaves (`KeyConfig`)

- Bean `RSAKey rsaKey()` → gera um par RSA de 2048 bits com `kid` `auth-key-1`.
- Bean `JWKSet jwkSet(RSAKey)` → constrói um JWKS contendo **apenas a parte pública**
  (`rsaKey.toPublicJWK()`).

### 5.6 Segurança (`SecurityConfig`)

- CORS habilitado (usa o `CorsConfigurationSource` de `CorsConfig`).
- CSRF desabilitado (API stateless).
- Sessão `STATELESS`.
- Liberados sem autenticação: `/auth/**`, `/.well-known/**`, `/actuator/health`. Qualquer outra rota
  exige autenticação.
- Bean `PasswordEncoder` = `BCryptPasswordEncoder`, usado para **conferir** a senha no login.

### 5.7 DTOs (`AuthDtos`)

- `LoginRequest { login, senha }` — corpo do `POST /auth/login`.
- `RefreshRequest { refreshToken }` — corpo de `POST /auth/refresh` e `POST /auth/logout`.
- `TokenResponse { accessToken, refreshToken, tokenType, expiresIn, login, roles }` — resposta de
  login e de refresh. `tokenType` é sempre `"Bearer"`; `expiresIn` é o TTL do access token em
  segundos; `roles` é a lista **sem** prefixo (ex.: `["ADMIN"]`) só para o frontend exibir/decidir
  menu.

### 5.8 Serviços

**`JwtService`** — gera o access token (ver seção 4 para os claims). Expõe `getAccessTtlSeconds()`.

**`RefreshTokenService`** — cuida do ciclo de vida do refresh token:
- `emitir(usuarioId)` → gera 48 bytes aleatórios (`SecureRandom`), codifica em Base64 URL-safe (esse
  é o **valor cru** devolvido ao cliente), salva na tabela `token` apenas o **hash SHA-256** desse
  valor, com `expira_em = agora + refresh-token-ttl`. Retorna o valor cru.
- `validar(rawToken)` → calcula o hash, busca na tabela; lança erro se não existe, se está
  `revogado`, ou se `expira_em` já passou. Retorna o `Token`.
- `revogar(rawToken)` → marca `revogado = true`.

**`AuthService`** — orquestra:
- `login(LoginRequest)` → busca o usuário por login; se não existe, ou está inativo, ou a senha não
  confere (BCrypt), lança `BadCredentialsException`. Senão, chama `emitirTokens`.
- `refresh(rawRefreshToken)` → valida o refresh token, recupera o usuário, **revoga o refresh token
  antigo** (rotação) e emite tokens novos.
- `logout(rawRefreshToken)` → revoga o refresh token.
- `emitirTokens(usuario)` → monta o `TokenResponse` com access token (JWT) + refresh token novo.

### 5.9 Controllers e endpoints

**`AuthController`** (base `/auth`):

- `POST /auth/login`
  - Corpo: `{ "login": "admin", "senha": "admin" }`
  - Resposta 200:
    ```json
    {
      "accessToken": "eyJ...",
      "refreshToken": "Q2c...",
      "tokenType": "Bearer",
      "expiresIn": 900,
      "login": "admin",
      "roles": ["ADMIN"]
    }
    ```
  - Erros: 401 (credenciais inválidas / usuário inativo).

- `POST /auth/refresh`
  - Corpo: `{ "refreshToken": "Q2c..." }`
  - Resposta 200: mesmo formato do login (com tokens novos).
  - Erros: 400 (refresh token inválido/expirado/revogado).

- `POST /auth/logout`
  - Corpo: `{ "refreshToken": "Q2c..." }`
  - Resposta 204 (sem corpo). Revoga o refresh token.

**`JwksController`**:

- `GET /.well-known/jwks.json` → devolve o JWKS com a chave pública. Exemplo (resumido):
  ```json
  { "keys": [ { "kty": "RSA", "kid": "auth-key-1", "n": "...", "e": "AQAB" } ] }
  ```

### 5.10 Tratamento de erros (`GlobalExceptionHandler`)

- `BadCredentialsException` → HTTP 401 com corpo `{ timestamp, status, error, message }`.
- `IllegalArgumentException` → HTTP 400 com o mesmo formato.

---

## 6. crud-service em detalhe

**Porta:** 8082. **Pacote base:** `com.example.crud`. É o **dono do schema** e um **resource
server** (valida JWT, não emite).

### 6.1 Dependências (`pom.xml`)

- `spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`,
  `spring-boot-starter-security`.
- `spring-boot-starter-oauth2-resource-server` — para validar o JWT via JWKS.
- `spring-boot-flyway` — **módulo de autoconfiguração do Flyway do Spring Boot 4** (sem ele, no
  Spring Boot 4, o Flyway **não roda**; veja a seção 14).
- `flyway-core` e `flyway-database-postgresql` — a biblioteca Flyway e o suporte a PostgreSQL.
- `org.postgresql:postgresql` (runtime).

### 6.2 Configuração (`application.yml`)

- `server.port: 8082`.
- `spring.datasource` → `jwtdb`, `postgres`/`postgres`.
- `spring.jpa.hibernate.ddl-auto: none` → o Hibernate **não** mexe no schema; quem cria é o Flyway.
- `spring.flyway.enabled: true` e `spring.flyway.locations: classpath:db/migration`.
- `spring.security.oauth2.resourceserver.jwt.jwk-set-uri:` →
  `http://localhost:8081/.well-known/jwks.json`. É daqui que o crud baixa a chave pública para
  validar os tokens.

### 6.3 Entidades JPA

- `Perfil` (`id` autoincremento, `nome` único, `descricao`).
- `Usuario` (`id`, `login`, `senha`, `nome`, `email`, `ativo`, `criadoEm`, e `@ManyToMany` `perfis`
  com `@JoinTable(name = "usuario_perfil", ...)`, carregamento `EAGER`).
- `Token` (`id`, `usuarioId`, `tipo`, `tokenHash`, `expiraEm`, `revogado`, `criadoEm`).

### 6.4 Repositórios

- `PerfilRepository` — `findByNome`, `existsByNome`.
- `UsuarioRepository` — `findByLogin`, `existsByLogin`.
- `TokenRepository` — `findByUsuarioId`.

### 6.5 DTOs

- `PerfilDtos.PerfilRequest { nome, descricao }` e `PerfilResponse { id, nome, descricao }`.
- `UsuarioDtos.UsuarioCreateRequest { login, senha, nome, email, ativo, perfilIds }` — para criar.
- `UsuarioDtos.UsuarioUpdateRequest { nome, email, ativo, senha (opcional), perfilIds }` — para
  atualizar. Se `senha` vier em branco/nula, a senha atual é mantida.
- `UsuarioDtos.UsuarioResponse { id, login, nome, email, ativo, criadoEm, perfis }`.
- `TokenDtos.TokenResponse { id, usuarioId, tipo, expiraEm, revogado, criadoEm }`.

As validações (Bean Validation) garantem, por exemplo, `login`/`nome` não vazios, `senha` com no
mínimo 4 caracteres, `email` em formato válido.

### 6.6 Conversão (`DtoMapper`)

Converte entidades em DTOs de resposta (`toPerfil`, `toUsuario`, `toToken`), inclusive montando a
lista de perfis dentro do `UsuarioResponse`.

### 6.7 Serviços

- `PerfilService` — `listar`, `buscar(id)`, `criar` (lança `ConflictException` se o nome já existe),
  `atualizar`, `remover`. Lança `NotFoundException` quando o id não existe.
- `UsuarioService` — `listar`, `buscar`, `criar` (codifica a senha com BCrypt, resolve os perfis a
  partir de `perfilIds`, recusa login duplicado com `ConflictException`), `atualizar` (troca a senha
  só se vier preenchida; atualiza perfis só se `perfilIds` vier), `remover`. O método
  `resolverPerfis` busca cada perfil por id e lança `NotFoundException` se algum não existir.
- `TokenService` — `listar`, `listarPorUsuario(usuarioId)`, `revogar(id)` (marca `revogado = true`).

### 6.8 Controllers, endpoints e autorização

**`PerfilController`** (base `/perfis`):
- `GET /perfis` — lista todos. **Requer estar autenticado.**
- `GET /perfis/{id}` — busca um. Autenticado.
- `POST /perfis` — cria. **Requer perfil ADMIN** (`@PreAuthorize("hasRole('ADMIN')")`). Responde 201.
- `PUT /perfis/{id}` — atualiza. Requer ADMIN.
- `DELETE /perfis/{id}` — remove. Requer ADMIN. Responde 204.

**`UsuarioController`** (base `/usuarios`):
- `GET /usuarios` — lista. Autenticado.
- `GET /usuarios/{id}` — busca. Autenticado.
- `POST /usuarios` — cria. Requer ADMIN. Responde 201.
- `PUT /usuarios/{id}` — atualiza. Requer ADMIN.
- `DELETE /usuarios/{id}` — remove. Requer ADMIN. Responde 204.

**`TokenController`** (base `/tokens`, **toda a classe** exige ADMIN):
- `GET /tokens` — lista todos; aceita `?usuarioId=` para filtrar por usuário.
- `DELETE /tokens/{id}` — revoga (não apaga; marca `revogado=true`). Responde 204.

### 6.9 Segurança (`SecurityConfig`)

- `@EnableMethodSecurity` para habilitar `@PreAuthorize`.
- CORS habilitado; CSRF desabilitado; sessão `STATELESS`.
- `GET` em `/usuarios/**` e `/perfis/**` exige autenticação; qualquer outra rota exige autenticação;
  `/actuator/health` é liberado.
- `oauth2ResourceServer().jwt(...)` com um `JwtAuthenticationConverter` que lê a claim `roles` **sem
  prefixo** (de modo que `ROLE_ADMIN` no token vira a authority `ROLE_ADMIN`).
- `PasswordEncoder` = BCrypt (usado ao gravar a senha de usuários).

### 6.10 Erros (`GlobalExceptionHandler`)

- `NotFoundException` → 404.
- `ConflictException` → 409.
- `MethodArgumentNotValidException` (falha de validação) → 400, com um mapa `fields` apontando qual
  campo falhou e por quê.

### 6.11 Inicialização (`DataInitializer`)

Cria o usuário `admin/admin` com perfil `ADMIN` no primeiro start (ver seção 3.3).

---

## 7. integration-service em detalhe

**Porta:** 8083. **Pacote base:** `com.example.integration`. É um **resource server** que **importa
usuários de um CSV gravando direto no banco** (via JDBC, sem passar pelo crud-service).

### 7.1 Dependências (`pom.xml`)

- `spring-boot-starter-web`, `spring-boot-starter-jdbc` (usa `JdbcTemplate`, não JPA).
- `spring-boot-starter-security` + `spring-boot-starter-oauth2-resource-server` (valida o JWT).
- `spring-security-crypto` — para o `BCryptPasswordEncoder` (gera a senha inicial dos importados).
- `org.apache.commons:commons-csv:1.11.0` — parser de CSV.
- `org.postgresql:postgresql` (runtime).

### 7.2 Configuração (`application.yml`)

- `server.port: 8083`.
- `spring.datasource` → `jwtdb`, `postgres`/`postgres`.
- `spring.servlet.multipart.max-file-size: 10MB` e `max-request-size: 10MB` (limite do upload).
- `spring.security.oauth2.resourceserver.jwt.jwk-set-uri:` → JWKS do auth (`:8081`).
- `integration.default-perfil: USER` → perfil atribuído a cada usuário importado.
- `integration.default-senha: mudar123` → senha inicial (gravada como hash BCrypt) dos importados.

### 7.3 Segurança (`SecurityConfig`)

Igual em espírito ao do crud: CORS, CSRF off, stateless, resource server com a claim `roles` sem
prefixo, `@EnableMethodSecurity`, e `PasswordEncoder` BCrypt. Todas as rotas (exceto
`/actuator/health`) exigem autenticação.

### 7.4 DTOs (`ImportDtos`)

- `LinhaErro { linha, motivo }` — uma linha que falhou.
- `ImportResult { total, inseridos, ignorados, erros }` — relatório do import.

### 7.5 Serviço (`CsvImportService.importarUsuarios`)

Passo a passo do que o método faz, dentro de uma transação:

1. Busca no banco o `id` do perfil padrão (`integration.default-perfil`, ex.: `USER`). Se não existir,
   lança erro.
2. Gera o hash BCrypt da senha padrão (`integration.default-senha`) uma única vez (reaproveitado em
   todas as linhas).
3. Lê o CSV com **cabeçalho** usando `commons-csv`. As colunas esperadas são **`login`, `nome`,
   `email`** (a coluna `email` é opcional).
4. Para cada linha:
   - Se `login` ou `nome` estiverem vazios → registra um erro (`LinhaErro`) e segue.
   - Se já existe um usuário com aquele `login` → conta como **ignorado** (não duplica).
   - Senão, **insere** o usuário via `JdbcTemplate` (com `KeyHolder` para recuperar o `id` gerado,
     pedindo explicitamente a coluna `id`), grava `ativo = true` e `criado_em = now()`, e em seguida
     insere o vínculo em `usuario_perfil` (usuário ↔ perfil padrão). Conta como **inserido**.
   - Qualquer exceção naquela linha vira um `LinhaErro` (a importação continua nas demais).
5. Retorna o `ImportResult` com os totais e a lista de erros por linha.

### 7.6 Controller e endpoint

**`ImportController`** (base `/integration/import`):
- `POST /integration/import/usuarios`
  - `Content-Type: multipart/form-data`, campo `file` = o arquivo `.csv`.
  - **Requer perfil ADMIN.**
  - Resposta 200 com o `ImportResult`, por exemplo:
    ```json
    { "total": 3, "inseridos": 3, "ignorados": 0, "erros": [] }
    ```

### 7.7 Arquivo de exemplo

`integration-service/exemplos/usuarios.csv`:

```csv
login,nome,email
joao.silva,João Silva,joao.silva@exemplo.com
maria.souza,Maria Souza,maria.souza@exemplo.com
pedro.santos,Pedro Santos,pedro.santos@exemplo.com
```

Os usuários importados terão senha inicial `mudar123` (configurável) e perfil `USER`.

### 7.8 Erros (`GlobalExceptionHandler`)

`IllegalArgumentException` e `IllegalStateException` → 400 (ex.: CSV ilegível, perfil padrão
inexistente).

---

## 8. frontend em detalhe

SPA **Quasar v2 (Vue 3) em TypeScript**, servida pelo Vite na porta **9000**. Pacote base do app em
`src/`.

### 8.1 `package.json`

- **Dependências:** `quasar`, `vue`, `vue-router`, `pinia` (estado), `axios` (HTTP), `@quasar/extras`
  (ícones/fontes).
- **DevDependencies:** `@quasar/app-vite` (a CLI/bundler do Quasar com Vite), `typescript`,
  `vue-tsc` (checagem de tipos), `@types/node`, `autoprefixer`.
- **Scripts:** `dev` (`quasar dev`), `build` (`quasar build`), `typecheck` (`vue-tsc --noEmit`).
- `engines.node: ">=18"`.

### 8.2 `quasar.config.ts`

- `boot: ['pinia', 'axios']` → arquivos de inicialização rodados antes do app montar.
- `css: ['app.scss']`, `extras: ['roboto-font', 'material-icons']`.
- `build.typescript: { strict: true, vueShim: true }` → TypeScript em modo estrito.
- `build.vueRouterMode: 'hash'` → rotas usam `#/...` (por isso a URL fica `localhost:9000/#/login`).
- `build.env` → injeta `AUTH_URL`, `CRUD_URL`, `INTEGRATION_URL` no `process.env` do app (com
  default para `http://localhost:8081/8082/8083`).
- `devServer: { open: true, port: 9000 }`.
- `framework.plugins: ['Notify', 'Dialog', 'Loading']` → habilita `$q.notify`, `$q.dialog`, etc.

### 8.3 TypeScript (`tsconfig.json`, `src/env.d.ts`)

- `tsconfig.json` estende `./.quasar/tsconfig.json` (gerado pelo Quasar ao rodar `dev`/`build`).
- `src/env.d.ts` declara os tipos das variáveis em `process.env` (incluindo `AUTH_URL`, `CRUD_URL`,
  `INTEGRATION_URL`).

### 8.4 Tipos de domínio (`src/types/models.ts`)

Interfaces que espelham os DTOs do backend: `Perfil`, `Usuario`, `TokenResponse`, `LinhaErro`,
`ImportResult` e `Session` (o que é guardado no estado de autenticação).

### 8.5 Utilitário de erro (`src/utils/errors.ts`)

`apiErrorMessage(err, fallback)` — extrai a mensagem de erro de uma resposta Axios (`response.data.message`),
com fallback. Usado em todos os `catch` (que recebem `unknown` no TypeScript estrito).

### 8.6 Boot do Pinia (`src/boot/pinia.ts`)

Cria e instala o Pinia (`app.use(createPinia())`) antes do app montar, para que as stores estejam
disponíveis inclusive dentro do guard de rota.

### 8.7 Boot do Axios (`src/boot/axios.ts`)

Cria **três instâncias** Axios, uma por backend:
- `authApi` → `AUTH_URL` (8081).
- `crudApi` → `CRUD_URL` (8082).
- `integrationApi` → `INTEGRATION_URL` (8083).

As instâncias **protegidas** são `crudApi` e `integrationApi`. Para cada uma, são instalados:

- **Interceptor de request:** se houver `accessToken` no store, adiciona o header
  `Authorization: Bearer <accessToken>`.
- **Interceptor de response:** se a resposta for **401** e a requisição ainda não foi repetida,
  chama `tryRefresh()`:
  - `tryRefresh()` usa o `refreshToken` do store para chamar `POST /auth/refresh` no `authApi`.
    Há um controle de **uma única chamada de refresh concorrente** (várias requisições que falharem
    ao mesmo tempo compartilham a mesma promise de refresh).
    - Se o refresh funcionar, atualiza o store e **repete a requisição original** com o token novo.
    - Se falhar, limpa o store e redireciona para `/login`.

As três instâncias são exportadas (`authApi`, `crudApi`, `integrationApi`) e importadas diretamente
nas páginas.

### 8.8 Store de autenticação (`src/stores/auth.ts`)

Store Pinia chamada `auth`:
- **Estado:** `accessToken`, `refreshToken`, `login`, `roles`. É **carregado do `localStorage`** (chave
  `jwt-auth`) na inicialização, então a sessão sobrevive a um refresh da página.
- **Getters:**
  - `isAuthenticated` → `true` se há `accessToken` e ele ainda **não expirou** (decodifica o payload
    do JWT e compara `exp` com o relógio do navegador).
  - `isAdmin` → `true` se `roles` contém `ADMIN`.
- **Ações:** `setSession(session)` (grava o estado e persiste no `localStorage`), `persist()`,
  `clear()` (zera o estado e remove do `localStorage`).

### 8.9 Rotas (`src/router/routes.ts` e `src/router/index.ts`)

Rotas (`routes.ts`):
- `/login` → `LoginPage.vue`, com `meta.public = true`.
- `/` → `MainLayout.vue` (layout autenticado), com filhos:
  - `''` → redireciona para `/usuarios`.
  - `usuarios` → `UsuariosPage.vue`.
  - `perfis` → `PerfisPage.vue`.
  - `importacao` → `ImportPage.vue`, com `meta.admin = true` (só ADMIN).
- `/:catchAll(.*)*` → `ErrorNotFound.vue`.

Há também uma **augmentation** do tipo `RouteMeta` do vue-router para tipar `public?` e `admin?`.

Guard global (`index.ts`, `Router.beforeEach`):
- Se a rota **não** é pública e o usuário **não** está autenticado → redireciona para `/login`
  guardando a rota de destino em `?redirect=`.
- Se a rota é a de login e o usuário **já** está autenticado → manda para `/`.
- Se a rota exige `admin` e o usuário **não** é admin → manda para `/`.

O history é **hash** (`createWebHashHistory`), daí o `#` nas URLs.

### 8.10 Layout autenticado (`src/layouts/MainLayout.vue`)

- `QHeader` com botão de menu, título, o login do usuário e botão de logout.
- `QDrawer` (menu lateral) com itens **Usuários**, **Perfis** e — **só se `auth.isAdmin`** —
  **Importação CSV**.
- O logout chama `POST /auth/logout` (para revogar o refresh token), depois `auth.clear()` e
  redireciona para `/login`.
- `QPageContainer` com `<router-view />` (onde as páginas filhas são renderizadas).

### 8.11 Páginas

**`LoginPage.vue`** — tela de login. **Importante:** ela tem o **próprio `QLayout` + `QPageContainer`**,
porque o componente `QPage` só renderiza dentro de um layout, e a rota `/login` não passa pelo
`MainLayout`. O formulário chama `POST /auth/login`; em caso de sucesso, grava a sessão no store e
redireciona (respeitando `?redirect=`); em caso de erro, mostra um `$q.notify` negativo. Exibe a dica
`admin / admin`.

**`UsuariosPage.vue`** — `QTable` com a lista de usuários (colunas id, login, nome, e-mail, status,
perfis, ações). Carrega usuários e perfis em paralelo (`/usuarios` e `/perfis`). Tem um `QDialog` com
formulário para **criar** (precisa de login+senha) e **editar** (senha opcional; login não editável),
incluindo um `QSelect` múltiplo para escolher os perfis. Os botões de criar/editar/remover só
aparecem para ADMIN. Remoção pede confirmação via `$q.dialog`.

**`PerfisPage.vue`** — `QTable` com a lista de perfis (id, nome, descrição, ações) e um `QDialog`
para criar/editar perfil (nome + descrição). Ações restritas a ADMIN; remoção confirmada.

**`ImportPage.vue`** — um `QFile` para escolher o `.csv` e um botão **Importar** que faz o
`multipart/form-data` para `POST /integration/import/usuarios`. Mostra o resultado em chips (total,
inseridos, ignorados, erros) e lista os erros por linha, se houver.

**`ErrorNotFound.vue`** — página 404. Também tem o **próprio `QLayout`** (mesmo motivo da LoginPage:
a rota catch-all não passa pelo `MainLayout`).

---

## 9. Fluxos completos, passo a passo

### 9.1 Login

1. No frontend, o usuário digita `admin`/`admin` e envia.
2. `LoginPage` faz `POST http://localhost:8081/auth/login`.
3. `auth-service` busca o usuário `admin`, confere a senha com BCrypt, gera o access token (JWT
   RS256) e um refresh token (opaco, guardado como hash), e responde com o `TokenResponse`.
4. O frontend grava `accessToken`, `refreshToken`, `login` e `roles` no store (e no `localStorage`).
5. O guard libera as rotas autenticadas e o usuário é levado a `/usuarios`.

### 9.2 Requisição autenticada (ex.: listar usuários)

1. `UsuariosPage` faz `GET http://localhost:8082/usuarios` via `crudApi`.
2. O interceptor de request adiciona `Authorization: Bearer <accessToken>`.
3. O `crud-service` (resource server) valida a **assinatura** do token usando a chave pública que
   baixou do JWKS do `auth-service`, e confere o `exp`. Se válido, extrai as authorities da claim
   `roles`.
4. Como `GET /usuarios` só exige estar autenticado, a resposta 200 com a lista é devolvida.
5. Numa operação de escrita (`POST/PUT/DELETE`), o `@PreAuthorize("hasRole('ADMIN')")` checa se a
   authority `ROLE_ADMIN` está presente; se não, responde 403.

### 9.3 Refresh automático (access token expirado)

1. O access token vence (15 min). Numa próxima chamada ao crud/integration, o backend responde 401.
2. O interceptor de response detecta o 401, chama `tryRefresh()` → `POST /auth/refresh` com o refresh
   token.
3. `auth-service` valida o refresh token, **revoga o antigo**, emite um access token novo e um
   refresh token novo (rotação), e responde.
4. O frontend atualiza o store e **repete automaticamente** a requisição que falhou, agora com o
   token novo. O usuário nem percebe.
5. Se o refresh token também estiver inválido/expirado, o store é limpo e o usuário vai para
   `/login`.

### 9.4 Logout

1. O usuário clica em sair no `MainLayout`.
2. O frontend chama `POST /auth/logout` com o refresh token → `auth-service` marca `revogado=true`.
3. O store é limpo e o usuário volta para `/login`. (O access token continua tecnicamente válido até
   expirar, mas sem refresh token não há como renová-lo; por isso o TTL curto.)

### 9.5 Importação de CSV

1. Um ADMIN abre **Importação CSV**, escolhe o arquivo e clica em Importar.
2. O frontend faz `POST http://localhost:8083/integration/import/usuarios` (multipart) com o Bearer.
3. O `integration-service` valida o token (resource server) e exige `ROLE_ADMIN`.
4. O serviço lê o CSV, insere os usuários novos direto no banco (com senha padrão BCrypt e perfil
   `USER`), ignora logins já existentes e coleta erros por linha.
5. Responde com o `ImportResult`, que o frontend exibe em chips e lista de erros.

---

## 10. Configuração e variáveis de ambiente

Todos os valores têm **default**, então funciona sem configurar nada (desde que o Postgres esteja em
`localhost:5432` com `postgres/postgres` e o database `jwtdb` exista). Para sobrescrever:

**Backends** (variáveis de ambiente lidas pelos `application.yml`):

| Variável        | Default                                              | Usada por                        |
|-----------------|------------------------------------------------------|----------------------------------|
| `DB_URL`        | `jdbc:postgresql://localhost:5432/jwtdb`             | auth, crud, integration          |
| `DB_USER`       | `postgres`                                           | auth, crud, integration          |
| `DB_PASSWORD`   | `postgres`                                           | auth, crud, integration          |
| `AUTH_JWKS_URI` | `http://localhost:8081/.well-known/jwks.json`        | crud, integration                |
| `JWT_ISSUER`    | `auth-service`                                       | auth                             |
| `JWT_ACCESS_TTL`| `900` (segundos)                                     | auth                             |
| `JWT_REFRESH_TTL`| `1209600` (segundos)                                | auth                             |

O perfil padrão e a senha inicial dos importados estão fixos no `application.yml` do
integration-service (`integration.default-perfil` = `USER`, `integration.default-senha` = `mudar123`).

O CORS de cada backend aceita por padrão `http://localhost:9000`, sobrescrevível pela propriedade
`cors.allowed-origins` (lista).

**Frontend** (lidas em `quasar.config.ts` → `build.env`):

| Variável          | Default                  |
|-------------------|--------------------------|
| `AUTH_URL`        | `http://localhost:8081`  |
| `CRUD_URL`        | `http://localhost:8082`  |
| `INTEGRATION_URL` | `http://localhost:8083`  |

---

## 11. Como rodar tudo, na ordem correta

A ordem importa porque o **crud-service cria o schema** (do qual auth e integration dependem) e o
**auth-service expõe o JWKS** (do qual crud e integration dependem para validar tokens).

1. **PostgreSQL** rodando, com o database `jwtdb` criado:
   ```sql
   CREATE DATABASE jwtdb;
   ```

2. **crud-service** (cria as tabelas via Flyway e o usuário `admin/admin`):
   ```bash
   cd crud-service
   mvn spring-boot:run
   ```
   No log você deve ver o Flyway migrando: algo como `Migrating schema "public" to version "1 -
   schema"` e depois `... "2 - seed perfis"`. Ao final, as tabelas e o usuário admin existem.

3. **auth-service**:
   ```bash
   cd auth-service
   mvn spring-boot:run
   ```
   Confira que `GET http://localhost:8081/.well-known/jwks.json` responde com uma chave.

4. **integration-service**:
   ```bash
   cd integration-service
   mvn spring-boot:run
   ```

5. **frontend**:
   ```bash
   cd frontend
   npm install
   npx quasar dev
   ```
   O navegador abre em `http://localhost:9000`. Como você não está logado, o guard te leva para
   `http://localhost:9000/#/login`. Entre com **`admin` / `admin`**.

(Opcional) checagem de tipos do frontend: `npm run typecheck`.

---

## 12. Verificação ponta a ponta com curl

```bash
# 1. Login -> pega o access token
TOKEN=$(curl -s -X POST http://localhost:8081/auth/login \
  -H "Content-Type: application/json" \
  -d '{"login":"admin","senha":"admin"}' | jq -r .accessToken)

# 2. Listar usuarios no crud (valida o JWT via JWKS)
curl -s http://localhost:8082/usuarios -H "Authorization: Bearer $TOKEN"

# 3. Sem token -> 401
curl -s -o /dev/null -w "%{http_code}\n" http://localhost:8082/usuarios

# 4. Criar um perfil novo (exige ADMIN)
curl -s -X POST http://localhost:8082/perfis \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"nome":"GESTOR","descricao":"Gestor de area"}'

# 5. Importar usuarios a partir do CSV de exemplo (exige ADMIN)
curl -s -X POST http://localhost:8083/integration/import/usuarios \
  -H "Authorization: Bearer $TOKEN" \
  -F "file=@integration-service/exemplos/usuarios.csv"
```

---

## 13. Decisões de projeto e por quê

- **Banco único compartilhado.** O `crud-service` é o dono do schema (Flyway). O `auth-service` lê
  usuário/perfil para autenticar e grava refresh tokens. O `integration-service` grava direto via
  JDBC (em lote). Auth e integration usam `ddl-auto=none` e **não** versionam schema — para não haver
  duas fontes de verdade sobre a estrutura do banco.
- **RS256 + JWKS** (assimétrico) em vez de HS256 (segredo compartilhado): só o `auth-service` pode
  **assinar** tokens; os demais só **verificam** com a chave pública. Isso evita espalhar um segredo
  capaz de forjar tokens.
- **Access token curto + refresh token longo e revogável.** O access token é stateless (rápido de
  validar, sem ir ao banco). O refresh token fica no banco (como hash) e pode ser revogado (logout,
  rotação), dando controle sobre sessões.
- **Senhas com BCrypt** sempre; nunca texto puro.
- **Chave RSA gerada em memória no startup** — simples para desenvolvimento. **Em produção**, isso
  deve mudar: a chave deve ser **persistida** (keystore/PEM/secret manager) e injetada por
  configuração, senão cada reinício do auth-service invalida todos os tokens já emitidos.
- **Spring Boot 4 modular.** No Spring Boot 4 as autoconfigurações foram divididas em módulos. Por
  isso o `crud-service` declara explicitamente `spring-boot-flyway` (o módulo de autoconfiguração do
  Flyway) além da biblioteca `flyway-core`.

---

## 14. Solução de problemas

**`relation "usuario" does not exist` ao subir o crud-service.**
Significa que o Flyway não rodou e as tabelas não foram criadas. No Spring Boot 4, só `flyway-core`
não basta — é preciso o módulo de autoconfiguração `org.springframework.boot:spring-boot-flyway`
(já incluído no `pom.xml` do crud). Confirme que ele está nas dependências, que
`spring.flyway.enabled` não está `false`, e que existem migrações em
`crud-service/src/main/resources/db/migration`. Para inspecionar:
```sql
\c jwtdb
\dt
SELECT version, description, success FROM flyway_schema_history ORDER BY installed_rank;
```

**A tela de login (ou a 404) aparece em branco.**
O componente `QPage` do Quasar só renderiza dentro de um `QLayout` + `QPageContainer`. As rotas
`/login` e a catch-all (404) não passam pelo `MainLayout`, então essas páginas trazem o próprio
`QLayout` embutido. Se criar outra página fora do `MainLayout`, faça o mesmo.

**Chamadas do frontend falham com erro de CORS.**
Os backends liberam `http://localhost:9000`. Se você servir o frontend em outra origem, ajuste
`cors.allowed-origins` nos backends.

**`npm warn EBADENGINE ... required node ^18 || ^20 || ^22`.**
Era uma restrição antiga do `engines`. Agora está `>=18`, compatível com Node 24. O aviso de
`glob deprecated` é de uma dependência transitiva e é inofensivo.

**auth-service loga `Using generated security password: ...`.**
É a senha padrão que o Spring Security gera quando não há `UserDetailsService` próprio. No
`auth-service` os endpoints `/auth/**` são liberados e a autenticação real é feita pelo `AuthService`
contra o banco — esse usuário/senha padrão **não é usado** e a linha pode ser ignorada.

**`mvn` não baixa dependências / erro de SSL (PKIX).**
Ambiente sem acesso ao repositório Maven central (ou atrás de proxy com certificado próprio). Rode o
build numa rede com acesso ao Maven central, ou configure o `settings.xml`/mirror corporativo.
