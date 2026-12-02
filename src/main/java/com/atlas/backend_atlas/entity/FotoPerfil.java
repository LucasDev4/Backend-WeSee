package com.atlas.backend_atlas.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Foto de perfil de um usuário (uma por usuário; o id é o do próprio usuário). */
@Entity
@Table(name = "foto_perfil")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FotoPerfil {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @Column(nullable = false, columnDefinition = "MEDIUMBLOB")
    private byte[] conteudo;

    @Column(name = "content_type", nullable = false, length = 30)
    private String contentType;

    @Column(name = "tamanho_bytes", nullable = false)
    private int tamanhoBytes;

    /** Horário do servidor; também compõe o ETag (muda a cada nova foto). */
    @Column(name = "atualizada_em", nullable = false)
    private LocalDateTime atualizadaEm;
}
