-- liquibase formatted sql

-- changeset jvadev:1000
INSERT INTO empresa (nombre, ruc, representante)
VALUES ('Maczanita S.A.C.', '20481234567', 'Carlos Mendoza');

-- changeset jvadev:1001
INSERT INTO sucursal (nombre, encargado, direccion, estado, empresa_id)
VALUES ('Sucursal Central', 'Juan Pérez', 'Av. Perú 123 - Lima', 1, 1),
       ('Sucursal Norte', 'María Torres', 'Av. Los Andes 456 - Trujillo', 1, 1);

-- changeset jvadev:1002
INSERT INTO empleado (nombres, apellidos, telefono, direccion, cargo)
VALUES ('Admin', 'Principal', '987654321', 'Jr. Sistemas 101', 'Administrador');

-- changeset jvadev:1003
INSERT INTO permisos (codigo, descripcion)
VALUES ('USR_CREATE', 'Crear usuarios');

-- changeset jvadev:1004
INSERT INTO rol (nombre, sucursal_id, estado)
VALUES ('ADMIN', 1, 1);

-- changeset jvadev:1005
INSERT INTO usuario (username, password, email, sucursal_id, rol_id, empleado_id)
VALUES ('admin',
           -- password encryptado: 123456
        '$2a$12$bMTWLURLUJb/muRwL7PtgeOrnpSCIKBeyMqvMvLP6wMy1WOh/eJQe',
        'admin@maczanita.com',
        1,
        1,
        1);