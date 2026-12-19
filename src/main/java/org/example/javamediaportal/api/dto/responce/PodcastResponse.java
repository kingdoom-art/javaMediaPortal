package org.example.javamediaportal.api.dto.responce;

import java.util.List;

public record PodcastResponse(Long id, String title, List<EpisodeResponse> episodes) {
}
