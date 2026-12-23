package com.campuscoders.backend.event.dto;

import java.time.Instant;

import com.campuscoders.backend.event.CampusEventType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateCampusEventRequest(
    @NotBlank @Size(max = 255) String title,
    @Size(max = 2000) String description,
    @NotNull CampusEventType type,
    @Size(max = 80) String platform,
    @NotNull Instant startsAt,
    Instant endsAt,
    @Size(max = 255) String actionLabel,
    @Size(max = 1000) @Pattern(regexp = "^$|https?://.+", message = "Action URL must start with http:// or https://") String actionUrl) {
}
