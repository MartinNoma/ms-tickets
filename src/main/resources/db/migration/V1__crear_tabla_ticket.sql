CREATE TABLE ticket (
    id BIGSERIAL PRIMARY KEY,
    id_usuario BIGINT NOT NULL,
    id_promocion BIGINT NOT NULL,
    comercio VARCHAR(150) NOT NULL,
    cantidad_personas INTEGER NOT NULL,
    consumo_promedio_por_persona NUMERIC(10,2) NOT NULL,
    porcentaje_descuento NUMERIC(5,2) NOT NULL,
    monto_consumo_estimado NUMERIC(12,2) NOT NULL,
    precio_ticket NUMERIC(12,2) NOT NULL,
    monto_descuento NUMERIC(12,2) NOT NULL,
    codigo_qr VARCHAR(64) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'DISPONIBLE',
    fecha_compra TIMESTAMP NOT NULL,
    fecha_uso TIMESTAMP
);

CREATE UNIQUE INDEX ux_ticket_codigo_qr ON ticket (codigo_qr);

CREATE INDEX ix_ticket_id_usuario ON ticket (id_usuario);

-- Respaldo en BD de la regla "1 ticket DISPONIBLE por usuario y promoción"
-- (evita duplicados si llegan dos compras en paralelo).
CREATE UNIQUE INDEX ux_ticket_usuario_promocion_disponible
    ON ticket (id_usuario, id_promocion)
    WHERE estado = 'DISPONIBLE';
