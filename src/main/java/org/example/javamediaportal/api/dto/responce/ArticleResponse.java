package org.example.javamediaportal.api.dto.responce;

import java.time.LocalDate;

public record ArticleResponse(Long id, String title, String body, String author, LocalDate publicationDate) {
}
