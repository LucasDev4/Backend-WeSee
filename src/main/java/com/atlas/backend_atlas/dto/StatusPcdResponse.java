package com.atlas.backend_atlas.dto;

/**
 * Status do aparelho do PCD, como o responsável o recebe (dentro de DadosPcdResponse.dados).
 * [conectado] = o app enviou dados há pouco (veja atlas.status.online-ttl-seconds). Os demais campos são o ÚLTIMO valor
 * informado pelo aparelho; [idadeSegundos] é calculada no servidor.
 */
public record StatusPcdResponse(
        Integer bateriaPercentual,
        Boolean carregando,
        boolean iaAtiva,
        boolean localizacaoAtiva,
        boolean conectado,
        String atualizadoEm,
        long idadeSegundos
) {}
