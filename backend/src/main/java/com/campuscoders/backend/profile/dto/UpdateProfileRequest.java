package com.campuscoders.backend.profile.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Request body for editing only profile-safe fields.
public record UpdateProfileRequest(
    @NotBlank @Size(max = 255) String fullName,
    @Size(max = 255) String university,
    @Size(max = 1000) String bio,
    @Size(max = 500) @Pattern(regexp = "^$|https?://.+", message = "LeetCode URL must start with http:// or https://") String leetcodeUrl,
    @Size(max = 500) @Pattern(regexp = "^$|https?://.+", message = "GeeksforGeeks URL must start with http:// or https://") String geeksforgeeksUrl,
    @Size(max = 500) @Pattern(regexp = "^$|https?://.+", message = "GitHub URL must start with http:// or https://") String githubUrl,
    @Size(max = 500) @Pattern(regexp = "^$|https?://.+", message = "LinkedIn URL must start with http:// or https://") String linkedinUrl,
    @Size(max = 500) @Pattern(regexp = "^$|https?://.+", message = "Portfolio URL must start with http:// or https://") String portfolioUrl,
    @Size(max = 1000) @Pattern(regexp = "^$|https?://.+", message = "Avatar URL must start with http:// or https://") String avatarUrl) {
}
