package org.example.javamediaportal.api.dto.responce;

import java.util.UUID;

public record VideoResponse(UUID id, String title, String url, Integer durationSeconds) {
}
