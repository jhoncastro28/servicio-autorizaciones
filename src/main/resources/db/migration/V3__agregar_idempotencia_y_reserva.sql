-- Las autorizaciones anteriores al servicio no tienen clave ni número de reserva
ALTER TABLE autorizacion ADD COLUMN clave_idempotencia VARCHAR(100) UNIQUE;
ALTER TABLE autorizacion ADD COLUMN numero_reserva VARCHAR(50);
