package com.atlas.backend_atlas.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record DetectedObject(

        @JsonProperty("class")
        String className,
        // nome em português para falar/mostrar (ex.: "Pessoa", "Placa de trânsito")
        String label,

        Double confidence,

        Position position,

        Proximity proximity,

        Priority priority

) {}
