-- =============================================================================
-- MIKHUY WANKA - Plataforma de Rescate y Donación de Alimentos
-- Estudiante: Angelo Jesús Quintana Rosales 
-- =============================================================================

CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario BIGSERIAL PRIMARY KEY,
    nombre_completo VARCHAR(120) NOT NULL,
    organizacion VARCHAR(140) NOT NULL,
    distrito VARCHAR(50) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    rol VARCHAR(20) NOT NULL CHECK (rol IN ('ADMIN', 'DONANTE', 'COMEDOR')),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_registro TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS donaciones_alimentos (
    id_donacion BIGSERIAL PRIMARY KEY,
    codigo_lote VARCHAR(25) NOT NULL UNIQUE,
    titulo VARCHAR(120) NOT NULL,
    categoria VARCHAR(40) NOT NULL,
    descripcion VARCHAR(500) NOT NULL,
    cantidad_kg NUMERIC(10, 2) NOT NULL CHECK (cantidad_kg > 0),
    raciones_estimadas INT NOT NULL,
    fecha_vencimiento DATE NOT NULL,
    distrito VARCHAR(50) NOT NULL,
    direccion_recojo VARCHAR(180) NOT NULL,
    estado VARCHAR(20) NOT NULL CHECK (estado IN ('DISPONIBLE', 'RESERVADO', 'ENTREGADO', 'VENCIDO')),
    fecha_publicacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_donante BIGINT NOT NULL,
    CONSTRAINT fk_donacion_usuario FOREIGN KEY (id_donante)
        REFERENCES usuarios(id_usuario) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS reservas_entregas (
    id_reserva BIGSERIAL PRIMARY KEY,
    codigo_reserva VARCHAR(25) NOT NULL UNIQUE,
    fecha_reserva TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_entrega TIMESTAMP,
    observaciones VARCHAR(300),
    estado VARCHAR(25) NOT NULL CHECK (estado IN ('PENDIENTE_RECOJO', 'ENTREGADO', 'CANCELADO')),
    id_donacion BIGINT NOT NULL,
    id_comedor BIGINT NOT NULL,
    CONSTRAINT fk_reserva_donacion FOREIGN KEY (id_donacion)
        REFERENCES donaciones_alimentos(id_donacion) ON DELETE CASCADE,
    CONSTRAINT fk_reserva_comedor FOREIGN KEY (id_comedor)
        REFERENCES usuarios(id_usuario) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS auditoria_seguridad (
    id_evento BIGSERIAL PRIMARY KEY,
    fecha_evento TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario_email VARCHAR(120) NOT NULL,
    tipo_evento VARCHAR(40) NOT NULL,
    detalle VARCHAR(400) NOT NULL,
    nivel_riesgo VARCHAR(20) NOT NULL
);

-- Índices B-Tree estratégicos para consultas filtradas y auditoría
CREATE INDEX IF NOT EXISTS idx_donaciones_estado_venc ON donaciones_alimentos(estado, fecha_vencimiento ASC);
CREATE INDEX IF NOT EXISTS idx_donaciones_distrito ON donaciones_alimentos(distrito);
CREATE INDEX IF NOT EXISTS idx_donaciones_donante ON donaciones_alimentos(id_donante);
CREATE INDEX IF NOT EXISTS idx_reservas_comedor ON reservas_entregas(id_comedor);
CREATE INDEX IF NOT EXISTS idx_auditoria_fecha ON auditoria_seguridad(fecha_evento DESC);
