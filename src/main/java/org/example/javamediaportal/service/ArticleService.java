package org.example.javamediaportal.service;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.example.javamediaportal.api.dto.request.ArticleRequest;
import org.example.javamediaportal.api.dto.responce.ArticleResponse;
import org.example.javamediaportal.entity.Article;
import org.example.javamediaportal.repository.ArticleRepository;
import org.example.javamediaportal.service.exception.ContentNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ArticleService {
    private final ArticleRepository repository;

    @Transactional
    public ArticleResponse create(ArticleRequest request) {
        Article article = new Article();
        updateFields(article, request);
        return toResponse(repository.save(article));
    }

    public ArticleResponse get(UUID id) {
        return toResponse(find(id));
    }

    public List<ArticleResponse> list() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public ArticleResponse update(UUID id, ArticleRequest request) {
        Article article = find(id);
        updateFields(article, request);
        return toResponse(article);
    }

    @Transactional
    public void delete(UUID id) {
        repository.delete(find(id));
    }

    /**
     * Поиск статьи по идентификатору, возвращается ошибка, если данных не найдено
     */
    private Article find(UUID id) {
        return repository.findById(id).orElseThrow(() -> new ContentNotFoundException("Article", id));
    }

    /*
     * Вспомогательный метод обновление полей
     */
    private void updateFields(Article article, ArticleRequest request) {
        article.setTitle(request.title());
        article.setBody(request.body());
        article.setAuthor(request.author());
        article.setPublicationDate(request.publicationDate());
    }

    private ArticleResponse toResponse(Article article) {
        return new ArticleResponse(article.getId(), article.getTitle(), article.getBody(),
                article.getAuthor(), article.getPublicationDate());
    }
}
