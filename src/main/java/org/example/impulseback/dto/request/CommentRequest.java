package org.example.impulseback.dto.request;
import jakarta.validation.constraints.*;
public record CommentRequest(@NotBlank @Size(max=3000) String content){}
