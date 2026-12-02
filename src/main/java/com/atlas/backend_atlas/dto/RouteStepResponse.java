package com.atlas.backend_atlas.dto;

public record RouteStepResponse(
        String instruction,
        String maneuverType,
        String maneuverModifier,
        String streetName,
        double distanceMeters,
        double durationSeconds,
        CoordinateDto location
) {}
