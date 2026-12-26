package com.campuscoders.backend.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

  @NotBlank
  @Size(max = 255)
  private String fullName;

  @Email
  @NotBlank
  @Size(max = 255)
  private String email;

  @NotBlank
  @Size(min = 6, max = 72)
  private String password;
}