package org.example.impulseback.dto.response;

import java.time.LocalDateTime;

public record CommentResponse(Long id, String content, LocalDateTime createdAt, Long authorId, Long newsId) {
}
