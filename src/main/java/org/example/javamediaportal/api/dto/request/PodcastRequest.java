package org.example.javamediaportal.api.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record PodcastRequest(
        @NotBlank @Size(max = 255) String title,
        @NotNull List<@NotNull @Valid EpisodeRequest> episodes) {
}
