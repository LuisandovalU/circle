-- =============================================================================
-- Migración Etapa 5 (Excelente): tabla de tokens de recuperación de contraseña.
-- Aditiva e idempotente: no toca las tablas existentes.
-- Uso (sobre una BD ya creada):
--   psql -d agenda-web -f migracion_etapa5.sql
-- =============================================================================

CREATE TABLE IF NOT EXISTS tag04_token_recuperacion (
    id_token SERIAL NOT NULL,
    fk_id_usuario int4 NOT NULL,
    tx_token_hash varchar(128) NOT NULL UNIQUE,
    ts_creado timestamp NOT NULL,
    ts_expira timestamp NOT NULL,
    ts_usado timestamp,
    PRIMARY KEY (id_token)
);

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE lower(conname) = 'fktag04_toke000001'
    ) THEN
        ALTER TABLE tag04_token_recuperacion
            ADD CONSTRAINT FKtag04_toke000001
            FOREIGN KEY (fk_id_usuario) REFERENCES tag01_usuario (id_usuario)
            ON DELETE CASCADE;
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS idx_tag04_fk_id_usuario
    ON tag04_token_recuperacion (fk_id_usuario);
