-- Migracion Etapa 1: contraseñas en texto plano -> BCrypt (pgcrypto)
CREATE EXTENSION IF NOT EXISTS pgcrypto;

UPDATE tag01_usuario
SET tx_password = crypt(tx_password, gen_salt('bf'))
WHERE tx_password NOT LIKE '$2%';
