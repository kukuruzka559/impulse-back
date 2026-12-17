package org.example.impulseback.dto.response;

import java.time.LocalDateTime;

public record MessageResponse(Long id, String content, String attachmentUrl, LocalDateTime createdAt, Long chatId,
                              Long senderId) {
}
