package com.campuscoders.backend.learningpath.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

// Request body accepted when an admin edits an existing topic.
public record UpdateTopicRequest(
    @NotNull Long learningPathId,
    @NotBlank @Size(max = 255) String title,
    @NotBlank @Size(max = 255) String slug,
    @Size(max = 1000) String description,
    @PositiveOrZero(message = "Estimated minutes must be zero or positive") Integer estimatedMinutes,
    @PositiveOrZero(message = "Sort order must be zero or positive") Integer sortOrder,
    @NotNull Boolean active) {
}