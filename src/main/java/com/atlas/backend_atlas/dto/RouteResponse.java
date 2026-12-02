package com.atlas.backend_atlas.dto;

import java.util.List;

public record RouteResponse(
        String provider,
        String profile,
        boolean walking,
        String warning,
        String safetyNotice,
        String attribution,
        double distanceMeters,
        double durationSeconds,
        List<CoordinateDto> coordinates,
        List<RouteStepResponse> steps
) {}
