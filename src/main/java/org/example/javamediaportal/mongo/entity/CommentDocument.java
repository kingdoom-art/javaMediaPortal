package org.example.javamediaportal.mongo.entity;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;
import org.example.javamediaportal.mongo.CommentContentType;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Getter
@Setter
@Document("comments")
public class CommentDocument {
    @Id
    private String id;
    private CommentContentType contentType;
    private String contentId;
    private String parentId;
    private String author;
    private String text;
    private Map<String, Object> metadata = new LinkedHashMap<>();

    @CreatedDate
    @Field("created_at")
    private Instant createdAt;

    @LastModifiedDate
    @Field("updated_at")
    private Instant updatedAt;
}
