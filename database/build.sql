-- =============================================================================
-- Script maestro de creación de base de datos PostgreSQL
-- Basado en: dinamyc/ejemplo-05/database/build.sql
-- Uso: psql -U postgres -f build.sql
-- =============================================================================

SELECT pg_terminate_backend(pid) FROM pg_stat_activity WHERE datname = 'agenda-web';

DROP DATABASE IF EXISTS "agenda-web";

CREATE DATABASE "agenda-web";

\c agenda-web
CREATE EXTENSION unaccent;

BEGIN;
\i create.sql
\i seed.sql
COMMIT;
