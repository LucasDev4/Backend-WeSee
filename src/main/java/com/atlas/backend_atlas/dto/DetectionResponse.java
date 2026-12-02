package com.atlas.backend_atlas.dto;

import java.util.List;


public record DetectionResponse(

        List<DetectedObject> objects,

        GuidanceResponse guidance,
        String scene

) {}
