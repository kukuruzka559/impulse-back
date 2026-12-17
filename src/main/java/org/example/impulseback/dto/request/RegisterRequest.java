package org.example.impulseback.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(@NotBlank @Size(max = 100) String firstName, @NotBlank @Size(max = 100) String lastName,
                              @NotBlank @Pattern(regexp = "^\\+?[0-9]{7,15}$") String phone,
                              @Email @Size(max = 255) String email,
                              @NotBlank @Size(min = 8, max = 100) String password) {
}
