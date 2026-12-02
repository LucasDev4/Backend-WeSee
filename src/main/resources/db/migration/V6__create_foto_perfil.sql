-- Foto de perfil (uma por usuário). Tabela separada de "users" para que a imagem NÃO seja carregada em toda requisição autenticada.
-- O app envia JPEG ~512 px (poucas dezenas de KB); o limite do servidor é configurável (atlas.photo.max-bytes).
CREATE TABLE foto_perfil (
    user_id       BIGINT      NOT NULL PRIMARY KEY,
    conteudo      MEDIUMBLOB  NOT NULL,
    content_type  VARCHAR(30) NOT NULL,
    tamanho_bytes INT         NOT NULL,
    atualizada_em DATETIME(6) NOT NULL,
    CONSTRAINT fk_foto_perfil_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);
