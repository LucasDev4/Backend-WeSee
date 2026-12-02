-- Último status conhecido do aparelho de cada PCD_VISUAL (UMA linha por pessoa, sem histórico).
-- Só é gravado enquanto existir ao menos um vínculo ATIVO com a permissão STATUS_DISPOSITIVO (ver StatusPcdService).
CREATE TABLE status_pcd (
    pcd_id             BIGINT      NOT NULL PRIMARY KEY,
    bateria_percentual INT         NULL,
    carregando         BOOLEAN     NULL,
    ia_ativa           BOOLEAN     NOT NULL,
    localizacao_ativa  BOOLEAN     NOT NULL,
    atualizado_em      DATETIME(6) NOT NULL,
    CONSTRAINT fk_status_pcd FOREIGN KEY (pcd_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT ck_status_bateria CHECK (bateria_percentual IS NULL OR bateria_percentual BETWEEN 0 AND 100)
);
