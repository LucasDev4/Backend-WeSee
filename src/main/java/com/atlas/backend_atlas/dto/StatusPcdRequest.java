package com.atlas.backend_atlas.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Corpo de POST /api/pcd/status. Quem é o PCD vem SEMPRE do token; o horário é o do servidor. */
public record StatusPcdRequest(
        @Min(value = 0, message = "Bateria deve estar entre 0 e 100")
        @Max(value = 100, message = "Bateria deve estar entre 0 e 100")
        Integer bateriaPercentual,

        Boolean carregando,

        @NotNull(message = "iaAtiva é obrigatório")
        Boolean iaAtiva,

        @NotNull(message = "localizacaoAtiva é obrigatório")
        Boolean localizacaoAtiva
) {}
