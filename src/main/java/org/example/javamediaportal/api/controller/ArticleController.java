package org.example.javamediaportal.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.example.javamediaportal.api.dto.request.ArticleRequest;
import org.example.javamediaportal.api.dto.responce.ArticleResponse;
import org.example.javamediaportal.api.error.ApiError;
import org.example.javamediaportal.service.ArticleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/articles")
@Tag(name = "Статьи")
public class ArticleController {
    private final ArticleService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать статью")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Статья создана",
                    content = @Content(schema = @Schema(implementation = ArticleResponse.class))),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации или некорректный JSON",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ArticleResponse create(@Valid @RequestBody ArticleRequest request) {
        return service.create(request);
    }

    @GetMapping
    @Operation(summary = "Получить список статей")
    public List<ArticleResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить статью")
    @ApiResponse(responseCode = "404", description = "Статья не найдена",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ArticleResponse get(@PathVariable UUID id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить статью")
    @ApiResponses({
            @ApiResponse(responseCode = "400", description = "Ошибка валидации или некорректный JSON",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Статья не найдена",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ArticleResponse update(@PathVariable UUID id, @Valid @RequestBody ArticleRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить статью")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Статья удалена", content = @Content),
            @ApiResponse(responseCode = "404", description = "Статья не найдена",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
