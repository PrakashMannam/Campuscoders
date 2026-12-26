package com.campuscoders.backend.learningpath.dto;

import com.campuscoders.backend.learningpath.DifficultyLevel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

// Request body accepted when an admin edits an existing learning path.
public record UpdateLearningPathRequest(
        @NotBlank @Size(max = 255) String title,
        @NotBlank @Size(max = 255) String slug,
        @Size(max = 1000) String description,
        @Size(max = 500) String shortDescription,
        @Size(max = 255) String iconName,
        @Size(max = 255) String category,
        @NotNull DifficultyLevel difficulty,
        @PositiveOrZero(message = "Estimated hours must be zero or positive") Integer estimatedHours,
        @NotNull Boolean active) {
}