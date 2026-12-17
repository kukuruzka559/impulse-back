package org.example.impulseback.dto.response;

import org.example.impulseback.entity.EventVisibility;

import java.time.LocalDateTime;

public record EventResponse(Long id, String title, String description, LocalDateTime startDateTime,
                            LocalDateTime endDateTime, String address, Double latitude, Double longitude,
                            String imageUrl, EventVisibility visibility, Long authorId, int participantCount) {
}
