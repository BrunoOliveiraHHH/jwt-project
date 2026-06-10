-- Schema base: perfil, usuario, usuario_perfil, token

CREATE TABLE perfil (
    id          BIGSERIAL PRIMARY KEY,
    nome        VARCHAR(50)  NOT NULL UNIQUE,
    descricao   VARCHAR(255)
);

CREATE TABLE usuario (
    id          BIGSERIAL PRIMARY KEY,
    login       VARCHAR(100) NOT NULL UNIQUE,
    senha       VARCHAR(100) NOT NULL,
    nome        VARCHAR(150) NOT NULL,
    email       VARCHAR(150),
    ativo       BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em   TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE TABLE usuario_perfil (
    usuario_id  BIGINT NOT NULL REFERENCES usuario(id) ON DELETE CASCADE,
    perfil_id   BIGINT NOT NULL REFERENCES perfil(id)  ON DELETE CASCADE,
    PRIMARY KEY (usuario_id, perfil_id)
);

CREATE TABLE token (
    id          BIGSERIAL PRIMARY KEY,
    usuario_id  BIGINT      NOT NULL REFERENCES usuario(id) ON DELETE CASCADE,
    tipo        VARCHAR(20) NOT NULL DEFAULT 'REFRESH',
    token_hash  VARCHAR(255) NOT NULL UNIQUE,
    expira_em   TIMESTAMP   NOT NULL,
    revogado    BOOLEAN     NOT NULL DEFAULT FALSE,
    criado_em   TIMESTAMP   NOT NULL DEFAULT now()
);

CREATE INDEX idx_token_usuario ON token(usuario_id);
CREATE INDEX idx_token_hash    ON token(token_hash);
