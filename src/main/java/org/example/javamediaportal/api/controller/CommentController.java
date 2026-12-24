package org.example.javamediaportal.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.example.javamediaportal.api.dto.request.CommentRequest;
import org.example.javamediaportal.api.dto.responce.CommentResponse;
import org.example.javamediaportal.api.error.ApiError;
import org.example.javamediaportal.mongo.CommentContentType;
import org.example.javamediaportal.service.CommentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/comments")
@Tag(name = "Комментарии")
public class CommentController {
    private final CommentService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать комментарий")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Комментарий создан",
                    content = @Content(schema = @Schema(implementation = CommentResponse.class))),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Контент не найден",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public CommentResponse create(
            @Parameter(description = "Тип контента: ARTICLE, VIDEO, PODCAST или EPISODE", required = true)
            @RequestParam CommentContentType contentType,
            @RequestParam UUID contentId,
            @Valid @RequestBody CommentRequest request) {
        return service.create(contentType, contentId, request, null);
    }

    @PostMapping("/{commentId}/replies")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Добавить вложенный ответ")
    public CommentResponse reply(
            @PathVariable String commentId,
            @RequestParam(required = false) CommentContentType contentType,
            @RequestParam(required = false) UUID contentId,
            @Valid @RequestBody CommentRequest request) {
        return service.create(contentType, contentId, request, commentId);
    }

    @GetMapping
    @Operation(summary = "Получить дерево комментариев")
    public List<CommentResponse> tree(@RequestParam CommentContentType contentType, @RequestParam UUID contentId) {
        return service.tree(contentType, contentId);
    }

    @PutMapping("/{commentId}")
    @Operation(summary = "Изменить комментарий")
    public CommentResponse update(
            @PathVariable String commentId,
            @RequestParam CommentContentType contentType,
            @RequestParam UUID contentId,
            @Valid @RequestBody CommentRequest request) {
        return service.update(contentType, contentId, commentId, request);
    }

    @DeleteMapping("/{commentId}")
    @Operation(summary = "Удалить комментарий и его ответы")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Комментарий и его ответы удалены", content = @Content),
            @ApiResponse(responseCode = "404", description = "Комментарий или контент не найдены",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<Void> delete(
            @PathVariable String commentId,
            @RequestParam CommentContentType contentType,
            @RequestParam UUID contentId) {
        service.delete(contentType, contentId, commentId);
        return ResponseEntity.noContent().build();
    }
}
