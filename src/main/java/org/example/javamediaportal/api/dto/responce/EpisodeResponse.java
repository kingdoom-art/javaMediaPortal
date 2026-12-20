package org.example.javamediaportal.api.dto.responce;

import java.util.UUID;

public record EpisodeResponse(UUID id, Integer episodeNumber, String title, String audioUrl, Integer durationSeconds) {
}
