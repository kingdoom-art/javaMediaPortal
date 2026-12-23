package org.example.javamediaportal.api.dto.responce;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record CommentResponse(
        String id,
        String contentType,
        String contentId,
        String parentId,
        String author,
        String text,
        Map<String, Object> metadata,
        Instant createdAt,
        Instant updatedAt,
        List<CommentResponse> replies) {
}
