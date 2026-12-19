-- ============================================================
-- Reportes de problema y consultas/solicitudes enviados desde el portal
-- ============================================================

CREATE TABLE support_report (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    application_id BIGINT NOT NULL,
    type VARCHAR(20) NOT NULL,
    message TEXT NOT NULL,
    status VARCHAR(20) NOT NULL,
    -- Motivo por el que no se pudieron adjuntar los logs (si corresponde)
    logs_error VARCHAR(1000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_by BIGINT,
    reviewed_at TIMESTAMP,
    rejection_reason VARCHAR(1000),
    sent_at TIMESTAMP,
    send_error VARCHAR(1000),
    CONSTRAINT fk_support_report_user
        FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_support_report_application
        FOREIGN KEY (application_id) REFERENCES applications(id),
    CONSTRAINT fk_support_report_reviewed_by
        FOREIGN KEY (reviewed_by) REFERENCES users(id),
    CONSTRAINT ck_support_report_type
        CHECK (type IN ('PROBLEMA', 'CONSULTA')),
    CONSTRAINT ck_support_report_status
        CHECK (status IN ('PENDIENTE', 'ENVIADO', 'RECHAZADO', 'ERROR_ENVIO'))
);

CREATE INDEX idx_support_report_user ON support_report (user_id);
CREATE INDEX idx_support_report_status ON support_report (status);

-- ============================================================
-- Adjuntos: imágenes del usuario y logs del día de creación
-- ============================================================

CREATE TABLE support_report_attachment (
    id BIGSERIAL PRIMARY KEY,
    report_id BIGINT NOT NULL,
    kind VARCHAR(10) NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    size_bytes BIGINT NOT NULL,
    data BYTEA NOT NULL,
    CONSTRAINT fk_support_report_attachment_report
        FOREIGN KEY (report_id) REFERENCES support_report(id) ON DELETE CASCADE,
    CONSTRAINT ck_support_report_attachment_kind
        CHECK (kind IN ('IMAGEN', 'LOG'))
);

CREATE INDEX idx_support_report_attachment_report ON support_report_attachment (report_id);

-- ============================================================
-- Cuenta SMTP que envía los reportes (una sola fila).
-- La contraseña se guarda cifrada (AES-GCM) con MAIL_CONFIG_KEY.
-- Se carga con PUT /api/mail-config; la migración no inserta valores.
-- ============================================================

CREATE TABLE mail_config (
    id SMALLINT PRIMARY KEY,
    host VARCHAR(255) NOT NULL,
    port INTEGER NOT NULL,
    username VARCHAR(255) NOT NULL,
    password VARCHAR(2000) NOT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_mail_config_single_row
        CHECK (id = 1)
);
