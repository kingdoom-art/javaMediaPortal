package org.example.javamediaportal.mongo.config;

import io.mongock.api.annotations.ChangeUnit;
import io.mongock.api.annotations.Execution;
import io.mongock.api.annotations.RollbackExecution;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.domain.Sort.Direction;

@ChangeUnit(id = "comments-indexes", order = "001", author = "java-media-portal")
public class CommentMongoMigration {
    private static final String COLLECTION = "comments";

    @Execution
    public void createIndexes(MongoTemplate template) {
        template.indexOps(COLLECTION).createIndex(new Index()
                .on("contentType", Direction.ASC)
                .on("contentId", Direction.ASC)
                .named("comments_content_idx"));
        template.indexOps(COLLECTION).createIndex(new Index()
                .on("parentId", Direction.ASC)
                .named("comments_parent_idx"));
        template.indexOps(COLLECTION).createIndex(new Index()
                .on("created_at", Direction.ASC)
                .named("comments_created_idx"));
    }

    @RollbackExecution
    public void rollback(MongoTemplate template) {
        template.indexOps(COLLECTION).dropIndex("comments_content_idx");
        template.indexOps(COLLECTION).dropIndex("comments_parent_idx");
        template.indexOps(COLLECTION).dropIndex("comments_created_idx");
    }
}
