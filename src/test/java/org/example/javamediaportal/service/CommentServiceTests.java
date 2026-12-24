package org.example.javamediaportal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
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
    void createsReplyToNestedReplyAndBuildsThreeLevelTreeTest() {
        List<CommentDocument> stored = new ArrayList<>();
        when(comments.save(any(CommentDocument.class))).thenAnswer(invocation -> {
            CommentDocument document = invocation.getArgument(0);
            stored.add(document);
            return document;
        });
        when(comments.findById(any())).thenAnswer(invocation -> stored.stream()
                .filter(document -> document.getId().equals(invocation.getArgument(0)))
                .findFirst());
        when(comments.findByContentTypeAndContentIdOrderByCreatedAtAsc(CommentContentType.ARTICLE, CONTENT_ID.toString()))
                .thenAnswer(invocation -> List.copyOf(stored));

        CommentRequest request = new CommentRequest("Alice", "Reply", null);
        var root = service.create(CommentContentType.ARTICLE, CONTENT_ID, request, null);
        var reply = service.create(CommentContentType.ARTICLE, CONTENT_ID, request, root.id());
        var nested = service.create(CommentContentType.ARTICLE, CONTENT_ID, request, reply.id());
        var sibling = service.create(CommentContentType.ARTICLE, CONTENT_ID, request, root.id());

        assertEquals(reply.id(), nested.parentId());
        var tree = service.tree(CommentContentType.ARTICLE, CONTENT_ID);
        assertEquals(1, tree.size());
        assertEquals(root.id(), tree.get(0).id());
        assertEquals(List.of(reply.id(), sibling.id()), tree.get(0).replies().stream().map(comment -> comment.id()).toList());
        assertEquals(nested.id(), tree.get(0).replies().get(0).replies().get(0).id());
        assertEquals(reply.id(), tree.get(0).replies().get(0).replies().get(0).parentId());
        assertEquals(List.of(), tree.get(0).replies().get(1).replies());
    }

    @Test
    void repliesToNestedCommentWithoutExistingContentTest() {
        CommentDocument parent = comment("nested", "root", "Reply");
        when(comments.findById("nested")).thenReturn(Optional.of(parent));
        when(comments.save(any(CommentDocument.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.create(null, null, new CommentRequest("Alice", "Answer", null), "nested");

        assertEquals("nested", response.parentId());
        assertEquals("ARTICLE", response.contentType());
        assertEquals(CONTENT_ID.toString(), response.contentId());
        verify(contentService, never()).checkExists(any(), any());
    }

    @Test
    void acceptsMatchingReplySelectorWithoutExistingContentTest() {
        when(comments.findById("nested")).thenReturn(Optional.of(comment("nested", "root", "Reply")));
        when(comments.save(any(CommentDocument.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.create(CommentContentType.ARTICLE, CONTENT_ID,
                new CommentRequest("Alice", "Answer", null), "nested");

        assertEquals("nested", response.parentId());
        verify(contentService, never()).checkExists(any(), any());
    }

    @Test
    void rejectsReplyFromAnotherContentTest() {
        CommentDocument parent = comment("parent", null, "Other");
        parent.setContentId("00000000-0000-0000-0000-000000000002");
        when(comments.findById("parent")).thenReturn(Optional.of(parent));

        assertThrows(InvalidCommentParentException.class, () -> service.create(CommentContentType.ARTICLE, CONTENT_ID,
                new CommentRequest("Alice", "Reply", null), "parent"));
        verify(comments, never()).save(any());
    }

    @Test
    void rejectsReplyFromAnotherContentTypeTest() {
        when(comments.findById("parent")).thenReturn(Optional.of(comment("parent", null, "Root")));

        assertThrows(InvalidCommentParentException.class, () -> service.create(CommentContentType.VIDEO, null,
                new CommentRequest("Alice", "Reply", null), "parent"));
        verify(comments, never()).save(any());
    }

    @Test
    void rejectsReplyToMissingParentTest() {
        when(comments.findById("missing")).thenReturn(Optional.empty());

        assertThrows(org.example.javamediaportal.service.exception.CommentNotFoundException.class,
                () -> service.create(null, null, new CommentRequest("Alice", "Reply", null), "missing"));
        verify(comments, never()).save(any());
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
