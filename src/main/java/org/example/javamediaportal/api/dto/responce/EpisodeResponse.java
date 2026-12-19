package org.example.javamediaportal.api.dto.responce;

public record EpisodeResponse(Long id, Integer episodeNumber, String title, String audioUrl, Integer durationSeconds) {
}
