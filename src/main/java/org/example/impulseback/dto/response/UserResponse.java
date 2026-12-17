package org.example.impulseback.dto.response;

public record UserResponse(Long id, String firstName, String lastName, String phone, String email, String avatarUrl,
                           String description) {
}
