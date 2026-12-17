package org.example.impulseback.dto.request;
import jakarta.validation.constraints.*;
public record ProfileRequest(@NotBlank @Size(max=100) String firstName,@NotBlank @Size(max=100) String lastName,@Email String email,String avatarUrl,@Size(max=2000) String description){}
