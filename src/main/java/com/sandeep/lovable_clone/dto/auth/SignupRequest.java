package com.sandeep.lovable_clone.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SignupRequest(
      @NotBlank @Email String username,
      @Size(min = 4,max = 20) String name,
      @Size(min = 4) String password
) {
}
