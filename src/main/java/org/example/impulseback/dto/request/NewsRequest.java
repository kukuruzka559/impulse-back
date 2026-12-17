package org.example.impulseback.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NewsRequest(
        @NotBlank
        @Size(max = 250)
        String title,
        @NotBlank
        @Size(max = 10000)
        String content,
        String imageUrl) {
}
