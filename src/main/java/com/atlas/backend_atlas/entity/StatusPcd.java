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

/** Último status conhecido do aparelho de um PCD (uma linha por pessoa; o id é o do próprio PCD). */
@Entity
@Table(name = "status_pcd")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StatusPcd {

    @Id
    @Column(name = "pcd_id")
    private Long pcdId;

    /** null = o aparelho não informou. */
    @Column(name = "bateria_percentual")
    private Integer bateriaPercentual;

    @Column(name = "carregando")
    private Boolean carregando;

    @Column(name = "ia_ativa", nullable = false)
    private boolean iaAtiva;

    @Column(name = "localizacao_ativa", nullable = false)
    private boolean localizacaoAtiva;

    /** Horário do SERVIDOR no recebimento. */
    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;
}
