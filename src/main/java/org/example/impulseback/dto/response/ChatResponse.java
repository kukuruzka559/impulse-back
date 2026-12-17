package org.example.impulseback.dto.response;

import org.example.impulseback.entity.ChatType;

import java.time.LocalDateTime;
import java.util.List;

public record ChatResponse(Long id, String title, String description, String imageUrl, ChatType type,
                           LocalDateTime createdAt, Long creatorId, List<Long> memberIds) {
}
