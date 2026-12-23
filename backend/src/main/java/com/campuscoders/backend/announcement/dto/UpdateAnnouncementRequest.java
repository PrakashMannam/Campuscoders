package com.campuscoders.backend.announcement.dto;

import com.campuscoders.backend.announcement.AnnouncementCategory;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateAnnouncementRequest(
    @NotBlank @Size(max = 255) String title,
    @NotBlank @Size(max = 3000) String message,
    @NotNull AnnouncementCategory category,
    @Size(max = 255) String actionLabel,
    @Size(max = 1000) @Pattern(regexp = "^$|https?://.+", message = "Action URL must start with http:// or https://") String actionUrl,
    @NotNull Boolean active) {
}