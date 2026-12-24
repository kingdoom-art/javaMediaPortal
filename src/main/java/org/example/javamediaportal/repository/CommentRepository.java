package org.example.javamediaportal.repository;

import java.util.List;
import org.example.javamediaportal.mongo.CommentContentType;
import org.example.javamediaportal.mongo.entity.CommentDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CommentRepository extends MongoRepository<CommentDocument, String> {
    List<CommentDocument> findByContentTypeAndContentIdOrderByCreatedAtAsc(CommentContentType contentType, String contentId);
}
