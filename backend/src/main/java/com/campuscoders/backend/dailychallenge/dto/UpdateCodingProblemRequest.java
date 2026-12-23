package com.campuscoders.backend.dailychallenge.dto;

import com.campuscoders.backend.learningpath.DifficultyLevel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateCodingProblemRequest(
    @NotBlank(message = "Title must not be blank") @Size(max = 255) String title,
    @NotBlank(message = "Platform must not be blank") @Size(max = 255) String platform,
    @NotBlank(message = "Problem URL must not be blank") @Size(max = 255) @Pattern(regexp = "^https?://.+", message = "Problem URL must start with http:// or https://") String problemUrl,
    @NotNull(message = "Difficulty level must be provided") DifficultyLevel difficulty,
    @Size(max = 255) String tags,
    @NotNull(message = "Active status must be specified") Boolean active) {
}
