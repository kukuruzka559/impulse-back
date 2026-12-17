package org.example.impulseback.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Size;

public record MessageRequest(@Size(max = 10000) String content, String attachmentUrl) {
    @AssertTrue(message = "Content or attachment is required")
    public boolean hasPayload() {
        return (content != null && !content.isBlank()) || (attachmentUrl != null && !attachmentUrl.isBlank());
    }
}
