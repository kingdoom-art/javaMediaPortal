package org.example.javamediaportal.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record ArticleRequest(
        @NotBlank @Size(max = 255) String title,
        @NotBlank String body,
        @NotBlank @Size(max = 255) String author,
        @NotNull LocalDate publicationDate) {
}