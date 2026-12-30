-- Entrega el historial ya ordenado: filtra por afiliado y sigue el mismo orden de la consulta
CREATE INDEX ix_autorizacion_historial ON autorizacion (id_afiliado, fecha_servicio DESC, id DESC);
