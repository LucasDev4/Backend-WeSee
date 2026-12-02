package com.atlas.backend_atlas.dto;

public record GuidanceResponse(

        String message,

        Position direction,

        Priority priority

) {}
