package org.example.javamediaportal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.example.javamediaportal.api.dto.request.CommentRequest;
import org.example.javamediaportal.mongo.CommentContentType;
import org.example.javamediaportal.mongo.entity.CommentDocument;
import org.example.javamediaportal.repository.CommentRepository;
import org.example.javamediaportal.service.exception.InvalidCommentParentException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CommentServiceTests {
    private static final UUID CONTENT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @Mock CommentRepository comments;
    @Mock CommentContentService contentService;
    @InjectMocks CommentService service;

    @Test
    void createsCommentWithFlexibleMetadataTest() {
        org.mockito.Mockito.doNothing().when(contentService).checkExists(CommentContentType.ARTICLE, CONTENT_ID);
        when(comments.save(any(CommentDocument.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.create(CommentContentType.ARTICLE, CONTENT_ID,
                new CommentRequest("Alice", "Hello", Map.of("sentiment", "positive")), null);

        assertEquals("Alice", response.author());
        assertEquals("positive", response.metadata().get("sentiment"));
        verify(comments).save(any(CommentDocument.class));
    }

    @Test
    void buildsNestedCommentTreeTest() {
        org.mockito.Mockito.doNothing().when(contentService).checkExists(CommentContentType.ARTICLE, CONTENT_ID);
        CommentDocument root = comment("root", null, "Root");
        CommentDocument reply = comment("reply", "root", "Reply");
        when(comments.findByContentTypeAndContentIdOrderByCreatedAtAsc(CommentContentType.ARTICLE, CONTENT_ID.toString()))
                .thenReturn(List.of(root, reply));

        var tree = service.tree(CommentContentType.ARTICLE, CONTENT_ID);

        assertEquals(1, tree.size());
        assertEquals("root", tree.get(0).id());
        assertEquals("reply", tree.get(0).replies().get(0).id());
    }

    @Test
    void rejectsReplyFromAnotherContentTest() {
        org.mockito.Mockito.doNothing().when(contentService).checkExists(CommentContentType.ARTICLE, CONTENT_ID);
        CommentDocument parent = comment("parent", null, "Other");
        parent.setContentId("00000000-0000-0000-0000-000000000002");
        when(comments.findById("parent")).thenReturn(Optional.of(parent));

        assertThrows(InvalidCommentParentException.class, () -> service.create(CommentContentType.ARTICLE, CONTENT_ID,
                new CommentRequest("Alice", "Reply", null), "parent"));
    }

    private CommentDocument comment(String id, String parentId, String text) {
        CommentDocument comment = new CommentDocument();
        comment.setId(id);
        comment.setContentType(CommentContentType.ARTICLE);
        comment.setContentId(CONTENT_ID.toString());
        comment.setParentId(parentId);
        comment.setAuthor("Alice");
        comment.setText(text);
        return comment;
    }
}
