ALTER TABLE autorizacion ALTER COLUMN diagnostico TYPE VARCHAR(80);
COMMENT ON COLUMN autorizacion.diagnostico IS 'Cifrado por la aplicación con AES-GCM';
