package com.cyberguard.incident;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record IncidentRequest(
    @NotBlank String title,
    @NotBlank String description,
    @NotNull IncidentType type,
    @NotNull Severity severity,
    IncidentStatus status,
    String sourceIp,
    String affectedAsset
) {}
