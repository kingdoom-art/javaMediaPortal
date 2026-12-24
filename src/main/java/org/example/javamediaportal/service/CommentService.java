package org.example.javamediaportal.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.example.javamediaportal.api.dto.request.CommentRequest;
import org.example.javamediaportal.api.dto.responce.CommentResponse;
import org.example.javamediaportal.mongo.CommentContentType;
import org.example.javamediaportal.mongo.entity.CommentDocument;
import org.example.javamediaportal.repository.CommentRepository;
import org.example.javamediaportal.service.exception.CommentNotFoundException;
import org.example.javamediaportal.service.exception.InvalidCommentParentException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommentService {
    private final CommentRepository repository;
    private final CommentContentService contentService;

    @Transactional
    public CommentResponse create(CommentContentType type, UUID contentId, CommentRequest request, String parentId) {
        String resolvedContentId;
        if (parentId == null) {
            contentService.checkExists(type, contentId);
            resolvedContentId = contentId.toString();
        } else {
            CommentDocument parent = find(parentId);
            if ((type != null && parent.getContentType() != type)
                    || (contentId != null && !contentId.toString().equals(parent.getContentId()))) {
                throw new InvalidCommentParentException(parentId);
            }
            type = parent.getContentType();
            resolvedContentId = parent.getContentId();
        }

        CommentDocument comment = new CommentDocument();
        comment.setId(UUID.randomUUID().toString());
        comment.setContentType(type);
        comment.setContentId(resolvedContentId);
        comment.setParentId(parentId);
        comment.setAuthor(request.author());
        comment.setText(request.text());
        comment.setMetadata(request.metadata() == null ? new LinkedHashMap<>() : new LinkedHashMap<>(request.metadata()));

        Instant now = Instant.now();
        comment.setCreatedAt(now);
        comment.setUpdatedAt(now);

        return toResponse(repository.save(comment), List.of());
    }

    @Transactional(readOnly = true)
    public List<CommentResponse> tree(CommentContentType type, UUID contentId) {
        contentService.checkExists(type, contentId);

        //сбор деревакомментариев по переданному контенту
        List<CommentDocument> documents = repository.findByContentTypeAndContentIdOrderByCreatedAtAsc(type, contentId.toString());
        Map<String, List<CommentDocument>> children = new LinkedHashMap<>();

        for (CommentDocument document : documents) {
            children.computeIfAbsent(document.getParentId(), ignored -> new ArrayList<>()).add(document);
        }

        return children.getOrDefault(null, List.of()).stream()
                .map(comment -> toResponse(comment, buildReplies(comment.getId(), children)))
                .toList();
    }

    @Transactional
    public CommentResponse update(CommentContentType type, UUID contentId, String id, CommentRequest request) {
        contentService.checkExists(type, contentId);

        CommentDocument comment = find(id);
        checkBelongs(comment, type, contentId);
        comment.setAuthor(request.author());
        comment.setText(request.text());
        comment.setMetadata(request.metadata() == null ? new LinkedHashMap<>() : new LinkedHashMap<>(request.metadata()));
        comment.setUpdatedAt(Instant.now());

        return toResponse(repository.save(comment), List.of());
    }

    @Transactional
    public void delete(CommentContentType type, UUID contentId, String id) {
        contentService.checkExists(type, contentId);

        CommentDocument comment = find(id);
        checkBelongs(comment, type, contentId);

        List<CommentDocument> all = repository.findByContentTypeAndContentIdOrderByCreatedAtAsc(type, contentId.toString());
        deleteBranch(comment.getId(), all);
    }

    //рекурсивный сбор ответов на комментарий
    private List<CommentResponse> buildReplies(String parentId, Map<String, List<CommentDocument>> children) {
        return children.getOrDefault(parentId, List.of()).stream()
                .map(comment -> toResponse(comment, buildReplies(comment.getId(), children)))
                .toList();
    }

    //рекурсивное удаление комментариев
    private void deleteBranch(String parentId, List<CommentDocument> all) {
        all.stream().filter(comment -> parentId.equals(comment.getParentId()))
                .forEach(comment -> deleteBranch(comment.getId(), all));

        repository.deleteById(parentId);
    }

    private CommentDocument find(String id) {
        return repository.findById(id).orElseThrow(() -> new CommentNotFoundException(id));
    }

    private void checkBelongs(CommentDocument comment, CommentContentType type, UUID contentId) {
        if (comment.getContentType() != type
                || !contentId.toString().equals(comment.getContentId())) {
            throw new InvalidCommentParentException(comment.getId());
        }
    }

    private CommentResponse toResponse(CommentDocument comment, List<CommentResponse> replies) {
        return new CommentResponse(comment.getId(),
                comment.getContentType().name(),
                comment.getContentId(),
                comment.getParentId(),
                comment.getAuthor(),
                comment.getText(),
                comment.getMetadata(),
                comment.getCreatedAt(),
                comment.getUpdatedAt(),
                replies);
    }
}
