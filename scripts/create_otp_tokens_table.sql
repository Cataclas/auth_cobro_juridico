-- Crear tabla para tokens OTP temporales
CREATE TABLE otp_tokens (
    correo_electronico VARCHAR2(100) PRIMARY KEY,
    token VARCHAR2(100) NOT NULL,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    fecha_expiracion TIMESTAMP NOT NULL
);

-- Índice para limpieza automática de tokens expirados
CREATE INDEX idx_otp_tokens_expiracion ON otp_tokens(fecha_expiracion);