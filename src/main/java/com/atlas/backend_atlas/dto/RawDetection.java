package com.atlas.backend_atlas.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;


public record RawDetection(

        @JsonProperty("class")
        String objectClass,

        Double confidence,

        @JsonAlias({"x_min", "left"})
        Double x,

        @JsonAlias({"y_min", "top"})
        Double y,

        @JsonAlias({"w"})
        Double width,

        @JsonAlias({"h"})
        Double height

) {}
