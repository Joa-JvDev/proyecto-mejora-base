-- liquibase formatted sql

-- changeset jvadev:1
CREATE TABLE empresa
(
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    nombre        VARCHAR(255),
    ruc           VARCHAR(20),
    representante VARCHAR(255)
);

-- changeset jvadev:2
CREATE TABLE sucursal
(
    id         BIGINT PRIMARY KEY AUTO_INCREMENT,
    nombre     VARCHAR(255),
    encargado  VARCHAR(255),
    direccion  VARCHAR(255),
    estado     INT,
    empresa_id BIGINT NOT NULL,
    CONSTRAINT fk_sucursal_empresa FOREIGN KEY (empresa_id)
        REFERENCES empresa (id)
);

-- changeset jvadev:3
CREATE INDEX idx_sucursal_empresa ON sucursal (empresa_id);

-- changeset jvadev:4
CREATE TABLE empleado
(
    id        INT PRIMARY KEY AUTO_INCREMENT,
    dni       VARCHAR(8) UNIQUE,
    nombres   VARCHAR(150),
    apellidos VARCHAR(150),
    telefono  VARCHAR(20),
    direccion VARCHAR(255),
    cargo     VARCHAR(100)
);

-- changeset jvadev:5
CREATE TABLE permisos
(
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    codigo      VARCHAR(100) NOT NULL UNIQUE,
    descripcion VARCHAR(255)
);

-- changeset jvadev:6
CREATE INDEX idx_permiso_codigo ON permisos (codigo);

-- changeset jvadev:7
CREATE TABLE rol
(
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    nombre      VARCHAR(100),
    sucursal_id BIGINT NOT NULL,
    estado      INT,
    CONSTRAINT fk_rol_sucursal FOREIGN KEY (sucursal_id)
        REFERENCES sucursal (id)
);

-- changeset jvadev:8
CREATE INDEX idx_rol_sucursal ON rol (sucursal_id);

-- changeset jvadev:9
CREATE TABLE role_permissions
(
    rol_id     BIGINT NOT NULL,
    permiso_id BIGINT NOT NULL,
    PRIMARY KEY (rol_id, permiso_id),
    CONSTRAINT fk_role_perm_rol FOREIGN KEY (rol_id)
        REFERENCES rol (id) ON DELETE CASCADE,
    CONSTRAINT fk_role_perm_perm FOREIGN KEY (permiso_id)
        REFERENCES permisos (id) ON DELETE CASCADE
);

-- changeset jvadev:10
CREATE INDEX idx_role_perm_rol ON role_permissions (rol_id);

-- changeset jvadev:11
CREATE INDEX idx_role_perm_perm ON role_permissions (permiso_id);

-- changeset jvadev:12
CREATE TABLE usuario
(
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    username    VARCHAR(100) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    email       VARCHAR(150),
    sucursal_id BIGINT,
    rol_id      BIGINT       NOT NULL,
    empleado_id INT,
    CONSTRAINT fk_usuario_sucursal FOREIGN KEY (sucursal_id)
        REFERENCES sucursal (id),
    CONSTRAINT fk_usuario_rol FOREIGN KEY (rol_id)
        REFERENCES rol (id),
    CONSTRAINT fk_usuario_empleado FOREIGN KEY (empleado_id)
        REFERENCES empleado (id)
);

-- changeset jvadev:13
CREATE INDEX idx_user_username ON usuario (username);

-- changeset jvadev:14
CREATE INDEX idx_user_rol ON usuario (rol_id);

-- changeset jvadev:15
CREATE INDEX idx_user_sucursal ON usuario (sucursal_id);

-- changeset jvadev:16
CREATE TABLE refresh_token
(
    id         BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id    BIGINT       NOT NULL UNIQUE,
    token      VARCHAR(500) NOT NULL,
    expires_at TIMESTAMP    NOT NULL,
    CONSTRAINT fk_refresh_user FOREIGN KEY (user_id)
        REFERENCES usuario (id)
);

-- changeset jvadev:17
CREATE INDEX idx_rt_token ON refresh_token (token);