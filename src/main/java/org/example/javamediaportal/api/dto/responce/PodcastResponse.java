package org.example.javamediaportal.api.dto.responce;

import java.util.List;
import java.util.UUID;

public record PodcastResponse(UUID id, String title, List<EpisodeResponse> episodes) {
}
