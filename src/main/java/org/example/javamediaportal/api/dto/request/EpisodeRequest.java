package org.example.javamediaportal.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record EpisodeRequest(
        @NotNull @Positive Integer episodeNumber,
        @NotBlank @Size(max = 255) String title,
        @NotBlank @URL @Size(max = 2048) String audioUrl,
        @NotNull @Positive Integer durationSeconds) {
}
