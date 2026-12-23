package com.campuscoders.backend.discussion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateDiscussionReplyRequest(
    @NotBlank(message = "Reply content must not be blank") @Size(max = 3000) String content) {
}
