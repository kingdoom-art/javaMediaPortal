package org.example.javamediaportal.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.example.javamediaportal.api.error.ApiExceptionHandler;
import org.example.javamediaportal.api.dto.responce.CommentResponse;
import org.example.javamediaportal.mongo.CommentContentType;
import org.example.javamediaportal.api.controller.CommentController;
import org.example.javamediaportal.service.CommentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class CommentControllerTests {
    private static final UUID CONTENT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private MockMvc mvc;
    @Mock private CommentService service;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new CommentController(service))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void createCommentUsesQueryContentSelectorTest() throws Exception {
        when(service.create(eq(CommentContentType.ARTICLE), eq(CONTENT_ID), any(), eq(null)))
                .thenReturn(response("comment-1", null, "Hello"));

        mvc.perform(post("/api/comments")
                        .queryParam("contentType", "ARTICLE")
                        .queryParam("contentId", CONTENT_ID.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"author\":\"Alice\",\"text\":\"Hello\",\"metadata\":{\"source\":\"web\"}}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("comment-1"))
                .andExpect(jsonPath("$.contentType").value("ARTICLE"));
    }

    @Test
    void replyTreeUpdateAndDeleteUseOneControllerTest() throws Exception {
        when(service.create(eq(CommentContentType.VIDEO), eq(CONTENT_ID), any(), eq("root")))
                .thenReturn(response("reply-1", "root", "Reply"));
        when(service.tree(CommentContentType.VIDEO, CONTENT_ID))
                .thenReturn(List.of(response("root", null, "Root")));
        when(service.update(eq(CommentContentType.VIDEO), eq(CONTENT_ID), eq("root"), any()))
                .thenReturn(response("root", null, "Updated"));

        mvc.perform(post("/api/comments/root/replies")
                        .queryParam("contentType", "VIDEO")
                        .queryParam("contentId", CONTENT_ID.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"author\":\"Bob\",\"text\":\"Reply\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.parentId").value("root"));

        mvc.perform(get("/api/comments")
                        .queryParam("contentType", "VIDEO")
                        .queryParam("contentId", CONTENT_ID.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("root"));

        mvc.perform(put("/api/comments/root")
                        .queryParam("contentType", "VIDEO")
                        .queryParam("contentId", CONTENT_ID.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"author\":\"Bob\",\"text\":\"Updated\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("Updated"));

        mvc.perform(delete("/api/comments/root")
                        .queryParam("contentType", "VIDEO")
                        .queryParam("contentId", CONTENT_ID.toString()))
                .andExpect(status().isNoContent());
        verify(service).delete(CommentContentType.VIDEO, CONTENT_ID, "root");
    }

    @Test
    void repliesToNestedCommentAndReturnsThreeLevelTreeTest() throws Exception {
        var nested = response("nested", "reply", "Nested");
        var reply = response("reply", "root", "Reply");
        var root = response("root", null, "Root");
        when(service.create(eq(CommentContentType.ARTICLE), eq(CONTENT_ID), any(), eq("reply")))
                .thenReturn(nested);
        when(service.tree(CommentContentType.ARTICLE, CONTENT_ID))
                .thenReturn(List.of(new CommentResponse(root.id(), root.contentType(), root.contentId(), root.parentId(),
                        root.author(), root.text(), root.metadata(), root.createdAt(), root.updatedAt(),
                        List.of(new CommentResponse(reply.id(), reply.contentType(), reply.contentId(), reply.parentId(),
                                reply.author(), reply.text(), reply.metadata(), reply.createdAt(), reply.updatedAt(),
                                List.of(nested))))));

        mvc.perform(post("/api/comments/reply/replies")
                        .queryParam("contentType", "ARTICLE")
                        .queryParam("contentId", CONTENT_ID.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"author\":\"Alice\",\"text\":\"Nested\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("nested"))
                .andExpect(jsonPath("$.parentId").value("reply"));

        mvc.perform(get("/api/comments")
                        .queryParam("contentType", "ARTICLE")
                        .queryParam("contentId", CONTENT_ID.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].replies[0].id").value("reply"))
                .andExpect(jsonPath("$[0].replies[0].replies[0].id").value("nested"))
                .andExpect(jsonPath("$[0].replies[0].replies[0].parentId").value("reply"));
    }

    @Test
    void repliesWithoutContentSelectorTest() throws Exception {
        when(service.create(eq(null), eq(null), any(), eq("nested")))
                .thenReturn(response("answer", "nested", "Answer"));

        mvc.perform(post("/api/comments/nested/replies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"author\":\"Alice\",\"text\":\"Answer\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.parentId").value("nested"));
    }

    @Test
    void invalidCommentRequestReturnsValidationErrorTest() throws Exception {
        mvc.perform(post("/api/comments")
                        .queryParam("contentType", "PODCAST")
                        .queryParam("contentId", CONTENT_ID.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"author\":\"\",\"text\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    private CommentResponse response(String id, String parentId, String text) {
        return new CommentResponse(id, "ARTICLE", CONTENT_ID.toString(), parentId, "Alice", text,
                Map.of(), Instant.parse("2026-12-23T00:00:00Z"), Instant.parse("2026-12-23T00:00:00Z"), List.of());
    }
}
