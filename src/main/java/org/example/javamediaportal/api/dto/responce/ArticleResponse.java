package org.example.javamediaportal.api.dto.responce;

import java.time.LocalDate;
import java.util.UUID;

public record ArticleResponse(UUID id, String title, String body, String author, LocalDate publicationDate) {
}
