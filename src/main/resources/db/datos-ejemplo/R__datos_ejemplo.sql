INSERT INTO afiliado (id, documento, inicio_poliza, estado_poliza) VALUES
    ('AF-11', '1015437892', '2025-04-12', 'ACTIVA'),
    ('AF-12', '52914607',   '2026-11-25', 'ACTIVA'),
    ('AF-13', '80123945',   '2024-06-20', 'SUSPENDIDA'),
    ('AF-14', '1020785316', '2026-02-02', 'ACTIVA'),
    ('AF-15', '39784152',   '2023-09-18', 'ACTIVA')
ON CONFLICT DO NOTHING;

INSERT INTO servicio (codigo, nombre, carencia_dias, cupo_anual) VALUES
    ('CON-ESP', 'Consulta con especialista',       30,  6),
    ('ECO-ABD', 'Ecografía abdominal',             60,  2),
    ('TER-RES', 'Paquete de terapia respiratoria', 30,  3),
    ('CIR-CAT', 'Cirugía de cataratas',            180, 1)
ON CONFLICT DO NOTHING;
