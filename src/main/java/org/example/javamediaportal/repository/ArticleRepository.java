package org.example.javamediaportal.repository;

import org.example.javamediaportal.entity.Article;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface ArticleRepository extends JpaRepository<Article, UUID> {
}
