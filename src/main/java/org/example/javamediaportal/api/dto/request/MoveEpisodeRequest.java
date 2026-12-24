package org.example.javamediaportal.api.dto.request;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record MoveEpisodeRequest(@NotNull UUID targetPodcastId) {
}
