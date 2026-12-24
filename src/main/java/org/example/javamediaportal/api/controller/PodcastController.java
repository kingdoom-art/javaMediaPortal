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
import org.example.javamediaportal.api.dto.request.PodcastRequest;
import org.example.javamediaportal.api.dto.responce.PodcastResponse;
import org.example.javamediaportal.api.error.ApiError;
import org.example.javamediaportal.service.PodcastService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/podcasts")
@Tag(name = "Подкасты")
public class PodcastController {
    private final PodcastService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать подкаст")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Подкаст создан",
                    content = @Content(schema = @Schema(implementation = PodcastResponse.class))),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации или некорректный JSON",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public PodcastResponse create(@Valid @RequestBody PodcastRequest request) {
        return service.create(request);
    }

    @GetMapping
    @Operation(summary = "Получить список подкастов")
    public List<PodcastResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить подкаст")
    @ApiResponse(responseCode = "404", description = "Подкаст не найден",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public PodcastResponse get(@PathVariable UUID id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить подкаст", description = "Список эпизодов полностью заменяется переданным списком")
    @ApiResponses({
            @ApiResponse(responseCode = "400", description = "Ошибка валидации или некорректный JSON",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Подкаст не найден",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public PodcastResponse update(@PathVariable UUID id, @Valid @RequestBody PodcastRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить подкаст")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Подкаст удалён", content = @Content),
            @ApiResponse(responseCode = "404", description = "Подкаст не найден",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
