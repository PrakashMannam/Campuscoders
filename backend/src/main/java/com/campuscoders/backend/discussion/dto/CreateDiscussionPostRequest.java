package com.campuscoders.backend.discussion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateDiscussionPostRequest(
    @NotNull(message = "Category ID must be specified") Long categoryId,
    @NotBlank(message = "Title must not be blank") @Size(max = 255) String title,
    @NotBlank(message = "Content must not be blank") @Size(max = 5000) String content,
    @Size(max = 255) String tags) {
}
