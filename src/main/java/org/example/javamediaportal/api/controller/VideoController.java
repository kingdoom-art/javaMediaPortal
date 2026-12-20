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
import org.example.javamediaportal.api.dto.request.VideoRequest;
import org.example.javamediaportal.api.dto.responce.VideoResponse;
import org.example.javamediaportal.api.error.ApiError;
import org.example.javamediaportal.service.VideoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/videos")
@Tag(name = "Видео")
public class VideoController {
    private final VideoService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать видео")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Видео создано",
                    content = @Content(schema = @Schema(implementation = VideoResponse.class))),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации или некорректный JSON",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public VideoResponse create(@Valid @RequestBody VideoRequest request) {
        return service.create(request);
    }

    @GetMapping
    @Operation(summary = "Получить список видео")
    public List<VideoResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить видео")
    @ApiResponse(responseCode = "404", description = "Видео не найдено",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public VideoResponse get(@PathVariable UUID id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить видео")
    @ApiResponses({
            @ApiResponse(responseCode = "400", description = "Ошибка валидации или некорректный JSON",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Видео не найдено",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public VideoResponse update(@PathVariable UUID id, @Valid @RequestBody VideoRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить видео")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Видео удалено", content = @Content),
            @ApiResponse(responseCode = "404", description = "Видео не найдено",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
