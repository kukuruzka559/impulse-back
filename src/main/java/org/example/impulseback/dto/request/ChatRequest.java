package org.example.impulseback.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record ChatRequest(@Size(max = 200) String title, @Size(max = 2000) String description, String imageUrl,
                          @NotEmpty Set<Long> memberIds) {
}
