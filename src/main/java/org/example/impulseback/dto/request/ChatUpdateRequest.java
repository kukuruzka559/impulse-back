package org.example.impulseback.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatUpdateRequest(@NotBlank @Size(max = 200) String title) {
}
