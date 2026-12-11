-- =============================================================================
-- Migración Etapa 4 (JPA correcto): índices + unicidad para bases existentes.
-- Idempotente: puede ejecutarse varias veces sin error.
-- Uso (sobre una BD ya creada):
--   psql -h localhost -U agenda -d agenda-web -f migracion_etapa4.sql
--
-- Antes de aplicar el índice único, verificar que no existan duplicados
-- (mismo contacto + mismo tipo + mismo valor sin importar mayúsculas):
--   SELECT fk_id_contacto, fk_id_tipo, lower(tx_valor), count(*)
--     FROM tag03_medio_contacto
--    GROUP BY 1, 2, 3 HAVING count(*) > 1;
-- Si la consulta devuelve filas, primero hay que depurar esos medios desde
-- la aplicación; el CREATE UNIQUE INDEX fallará en caso contrario (a propósito).
-- =============================================================================

CREATE INDEX IF NOT EXISTS idx_tag02_fk_id_usuario ON tag02_contacto (fk_id_usuario);
CREATE INDEX IF NOT EXISTS idx_tag03_fk_id_contacto ON tag03_medio_contacto (fk_id_contacto);
CREATE INDEX IF NOT EXISTS idx_tag03_fk_id_tipo ON tag03_medio_contacto (fk_id_tipo);

CREATE UNIQUE INDEX IF NOT EXISTS uq_tag03_contacto_tipo_valor
    ON tag03_medio_contacto (fk_id_contacto, fk_id_tipo, lower(tx_valor));
