package org.example.javamediaportal.api.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record MoveEpisodeRequest(@NotNull @Positive Long targetPodcastId) {
}
