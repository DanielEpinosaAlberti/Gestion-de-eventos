-- Slice de seguridad JWT (Ejercicio 03): usuarios de la API y tokens revocados persistentes
CREATE SEQUENCE usuario_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE revoked_token_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE usuario (
    id BIGINT NOT NULL,
    username VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    rol VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_usuario_username UNIQUE (username)
);

CREATE TABLE revoked_token (
    id BIGINT NOT NULL,
    jti VARCHAR(255) NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_revoked_token_jti UNIQUE (jti)
);
