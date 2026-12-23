package org.example.javamediaportal.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Map;

public record CommentRequest(
        @NotBlank @Size(max = 255) String author,
        @NotBlank String text,
        Map<String, Object> metadata) {
}
