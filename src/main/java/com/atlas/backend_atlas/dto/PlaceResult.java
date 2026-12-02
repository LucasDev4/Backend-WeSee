package com.atlas.backend_atlas.dto;

public record PlaceResult(
        String name,
        String displayName,
        String shortAddress,
        double latitude,
        double longitude,
        String type,
        String category,
        String road,
        String suburb,
        String city,
        String state
) {}
