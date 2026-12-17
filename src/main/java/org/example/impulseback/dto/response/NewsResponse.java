package org.example.impulseback.dto.response;

import java.time.LocalDateTime;

public record NewsResponse(Long id, String title, String content, String imageUrl, LocalDateTime createdAt,
                           Long authorId, int likesCount, int commentsCount) {
}
