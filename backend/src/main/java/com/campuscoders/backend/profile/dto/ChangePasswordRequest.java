package com.campuscoders.backend.profile.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Request body for changing the current user's password safely.
public record ChangePasswordRequest(
    @NotBlank @Size(max = 72) String currentPassword,
    @NotBlank @Size(min = 6, max = 72) String newPassword) {
}