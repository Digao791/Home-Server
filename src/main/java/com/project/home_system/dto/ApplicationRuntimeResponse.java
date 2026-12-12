package com.project.home_system.dto;

public record ApplicationRuntimeResponse(
    Long applicationId,
    RuntimeState state,
    int running,
    int total
) {}