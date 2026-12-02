package com.atlas.backend_atlas.dto;

import com.fasterxml.jackson.annotation.JsonAlias;

import java.util.List;

public record DetectionRequest(

        @JsonAlias({"image_width", "img_width"})
        Integer imageWidth,

        @JsonAlias({"image_height", "img_height"})
        Integer imageHeight,

        @JsonAlias({"objects", "results", "predictions"})
        List<RawDetection> detections

) {}
