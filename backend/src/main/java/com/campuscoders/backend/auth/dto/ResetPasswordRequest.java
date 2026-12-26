package com.campuscoders.backend.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(
  @NotBlank
  @Size(max = 200)
    String token,
  
  @NotBlank
  @Size(min = 6, max = 72)
    String newPassword
) {
}
