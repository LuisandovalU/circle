-- =============================================================================
-- Proyecto Final: Agenda de Contactos Web (Multiusuario)
-- Materia: Programación Web | Secuencia: 5CM52 | UPIICSA - IPN
-- Esquema base tomado de: dinamyc/ejemplo-05/database/create.sql
-- =============================================================================

CREATE TABLE cag01_tipo_contacto (
    id_tipo SERIAL NOT NULL,
    tx_nombre varchar(100) NOT NULL,
    tx_descripcion varchar(255) NOT NULL,
    st_activo bool NOT NULL,
    PRIMARY KEY (id_tipo)
);

CREATE TABLE tag01_usuario (
    id_usuario SERIAL NOT NULL,
    tx_nombre varchar(100) NOT NULL,
    tx_primer_apellido varchar(100) NOT NULL,
    tx_segundo_apellido varchar(100),
    tx_username varchar(50) NOT NULL UNIQUE,
    tx_password varchar(256) NOT NULL,
    PRIMARY KEY (id_usuario)
);

CREATE TABLE tag02_contacto (
    id_contacto SERIAL NOT NULL,
    fk_id_usuario int4 NOT NULL,
    tx_nombre varchar(100) NOT NULL,
    tx_primer_apellido varchar(100) NOT NULL,
    tx_segundo_apellido varchar(100),
    tx_apodo varchar(20) NOT NULL,
    PRIMARY KEY (id_contacto)
);

-- Tabla auxiliar de seguridad (recuperación de contraseña): fuera del modelo
-- de negocio de 4 tablas, guarda solo el hash SHA-256 del token con caducidad.
CREATE TABLE tag04_token_recuperacion (
    id_token SERIAL NOT NULL,
    fk_id_usuario int4 NOT NULL,
    tx_token_hash varchar(128) NOT NULL UNIQUE,
    ts_creado timestamp NOT NULL,
    ts_expira timestamp NOT NULL,
    ts_usado timestamp,
    PRIMARY KEY (id_token)
);

CREATE TABLE tag03_medio_contacto (
    id_medio_contacto SERIAL NOT NULL,
    fk_id_contacto int4 NOT NULL,
    fk_id_tipo int4 NOT NULL,
    tx_valor varchar(255) NOT NULL,
    PRIMARY KEY (id_medio_contacto)
);

ALTER TABLE tag02_contacto
    ADD CONSTRAINT FKtag02_cont548851
    FOREIGN KEY (fk_id_usuario) REFERENCES tag01_usuario (id_usuario)
    ON DELETE CASCADE;

ALTER TABLE tag03_medio_contacto
    ADD CONSTRAINT FKtag03_medi265747
    FOREIGN KEY (fk_id_contacto) REFERENCES tag02_contacto (id_contacto)
    ON DELETE CASCADE;

ALTER TABLE tag03_medio_contacto
    ADD CONSTRAINT FKtag03_medi581297
    FOREIGN KEY (fk_id_tipo) REFERENCES cag01_tipo_contacto (id_tipo);

ALTER TABLE tag04_token_recuperacion
    ADD CONSTRAINT FKtag04_toke000001
    FOREIGN KEY (fk_id_usuario) REFERENCES tag01_usuario (id_usuario)
    ON DELETE CASCADE;

-- Índices por las consultas frecuentes (listado por usuario, medios y tokens)
CREATE INDEX idx_tag02_fk_id_usuario ON tag02_contacto (fk_id_usuario);
CREATE INDEX idx_tag03_fk_id_contacto ON tag03_medio_contacto (fk_id_contacto);
CREATE INDEX idx_tag03_fk_id_tipo ON tag03_medio_contacto (fk_id_tipo);
CREATE INDEX idx_tag04_fk_id_usuario ON tag04_token_recuperacion (fk_id_usuario);

-- Unicidad de username sin distinguir mayúsculas (coherente con findByUsernameIgnoreCase)
CREATE UNIQUE INDEX uq_tag01_username_lower
    ON tag01_usuario (lower(tx_username));

-- Duplicado exacto a nivel BD: mismo contacto + mismo tipo + mismo valor
-- sin distinguir mayúsculas. El mismo número SÍ puede ser Teléfono móvil
-- y WhatsApp (tipos distintos), como ocurre en el seed.
CREATE UNIQUE INDEX uq_tag03_contacto_tipo_valor
    ON tag03_medio_contacto (fk_id_contacto, fk_id_tipo, lower(tx_valor));
