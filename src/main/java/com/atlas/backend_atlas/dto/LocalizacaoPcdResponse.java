package com.atlas.backend_atlas.dto;

public record LocalizacaoPcdResponse(
        double latitude,
        double longitude,
        Double precisaoMetros,
        String atualizadoEm,
        long idadeSegundos
) {}
