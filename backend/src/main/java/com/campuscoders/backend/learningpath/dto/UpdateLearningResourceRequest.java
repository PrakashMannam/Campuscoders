package com.campuscoders.backend.learningpath.dto;

import com.campuscoders.backend.learningpath.DifficultyLevel;
import com.campuscoders.backend.learningpath.ResourceType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

// Request body accepted when an admin edits an existing learning resource.
public record UpdateLearningResourceRequest(
    @NotNull Long topicId,
    @NotBlank @Size(max = 255) String title,
    @Size(max = 1000) String description,
    @NotNull ResourceType type,
    @NotNull DifficultyLevel difficulty,
    @NotBlank @Size(max = 1000) @Pattern(regexp = "^https?://.+", message = "URL must start with http:// or https://") String url,
    @Size(max = 255) String provider,
    @Size(max = 1000) @Pattern(regexp = "^$|https?://.+", message = "Thumbnail URL must start with http:// or https://") String thumbnailUrl,
    @PositiveOrZero(message = "Estimated minutes must be zero or positive") Integer estimatedMinutes,
    @PositiveOrZero(message = "Sort order must be zero or positive") Integer sortOrder,
    @NotNull Boolean active) {
}